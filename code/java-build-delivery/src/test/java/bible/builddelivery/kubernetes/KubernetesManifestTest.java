package bible.builddelivery.kubernetes;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

class KubernetesManifestTest {

    private static final List<Map<String, Object>> DOCUMENTS = loadDocuments();

    @Test
    void deploymentPassesHardeningAudit() {
        Map<String, Object> deployment = find("Deployment", "catalog-api");
        Map<String, Object> spec = ManifestAudit.map(deployment.get("spec"));
        Map<String, Object> podSpec = ManifestAudit.map(
                ManifestAudit.map(spec.get("template")).get("spec"));
        Map<String, Object> container = ManifestAudit.maps(podSpec.get("containers")).getFirst();

        assertThat(ManifestAudit.auditDeployment(deployment)).isEmpty();
        assertThat(ManifestAudit.number(spec.get("replicas"))).isEqualTo(3);
        assertThat(ManifestAudit.number(podSpec.get("terminationGracePeriodSeconds"))).isEqualTo(45);
        assertThat(String.valueOf(container.get("image"))).contains("@sha256:");
        assertThat(ManifestAudit.map(container.get("lifecycle")).get("preStop")).isNotNull();
        assertThat(ManifestAudit.map(container.get("startupProbe"))).isNotEmpty();
        assertThat(ManifestAudit.map(container.get("readinessProbe"))).isNotEmpty();
        assertThat(ManifestAudit.map(container.get("livenessProbe"))).isNotEmpty();
        List<Map<String, Object>> volumes = ManifestAudit.maps(podSpec.get("volumes"));
        List<Map<String, Object>> mounts = ManifestAudit.maps(container.get("volumeMounts"));
        assertThat(volumes).hasSize(1);
        assertThat(volumes.getFirst().get("name")).isEqualTo("tmp");
        assertThat(mounts).hasSize(1);
        assertThat(mounts.getFirst().get("mountPath")).isEqualTo("/tmp");
    }

    @Test
    void pdbAndHpaProtectAvailabilityAndUseResourceRequests() {
        Map<String, Object> deployment = find("Deployment", "catalog-api");
        Map<String, String> labels = Map.of("app", "catalog-api");
        Map<String, Object> pdb = find("PodDisruptionBudget", "catalog-api");
        Map<String, Object> hpa = find("HorizontalPodAutoscaler", "catalog-api");
        Map<String, Object> hpaSpec = ManifestAudit.map(hpa.get("spec"));
        Map<String, Object> target = ManifestAudit.map(hpaSpec.get("scaleTargetRef"));
        Map<String, Object> metric = ManifestAudit.maps(hpaSpec.get("metrics")).getFirst();

        assertThat(ManifestAudit.selectorMatches(pdb, labels)).isTrue();
        assertThat(ManifestAudit.number(ManifestAudit.map(pdb.get("spec")).get("minAvailable"))).isEqualTo(2);
        assertThat(ManifestAudit.selectorMatches(deployment, labels)).isTrue();
        assertThat(String.valueOf(target.get("name"))).isEqualTo("catalog-api");
        assertThat(ManifestAudit.number(hpaSpec.get("minReplicas"))).isEqualTo(3);
        assertThat(ManifestAudit.number(hpaSpec.get("maxReplicas"))).isEqualTo(10);
        assertThat(ManifestAudit.number(ManifestAudit.map(ManifestAudit.map(metric.get("resource")).get("target"))
                .get("averageUtilization"))).isEqualTo(70);
        assertThat(ManifestAudit.number(ManifestAudit.map(ManifestAudit.map(hpaSpec.get("behavior"))
                .get("scaleDown")).get("stabilizationWindowSeconds"))).isEqualTo(300);
    }

    @Test
    void podSecurityAndServiceAccountUseLeastPrivilege() {
        Map<String, Object> namespace = find("Namespace", "catalog");
        Map<String, Object> account = find("ServiceAccount", "catalog-api");
        Map<String, Object> deployment = find("Deployment", "catalog-api");
        Map<String, Object> podSpec = ManifestAudit.map(ManifestAudit.map(
                ManifestAudit.map(deployment.get("spec")).get("template")).get("spec"));
        Map<String, Object> security = ManifestAudit.map(podSpec.get("securityContext"));
        Map<String, Object> containerSecurity = ManifestAudit.map(
                ManifestAudit.maps(podSpec.get("containers")).getFirst().get("securityContext"));

        assertThat(ManifestAudit.map(namespace.get("metadata")).get("labels").toString())
                .contains("pod-security.kubernetes.io/enforce=restricted");
        assertThat(account.get("automountServiceAccountToken")).isEqualTo(false);
        assertThat(podSpec.get("serviceAccountName")).isEqualTo("catalog-api");
        assertThat(security.get("runAsNonRoot")).isEqualTo(true);
        assertThat(ManifestAudit.map(security.get("seccompProfile")).get("type")).isEqualTo("RuntimeDefault");
        assertThat(containerSecurity.get("allowPrivilegeEscalation")).isEqualTo(false);
        assertThat(containerSecurity.get("readOnlyRootFilesystem")).isEqualTo(true);
        assertThat(ManifestAudit.strings(ManifestAudit.map(containerSecurity.get("capabilities")).get("drop")))
                .containsExactly("ALL");
    }

    @Test
    void networkPoliciesDefaultDenyAndAllowOnlyRequiredTraffic() {
        List<Map<String, Object>> policies = findAll("NetworkPolicy");
        Map<String, Object> deny = policies.stream()
                .filter(policy -> "default-deny".equals(ManifestAudit.map(policy.get("metadata")).get("name")))
                .findFirst()
                .orElseThrow();
        Map<String, Object> allow = policies.stream()
                .filter(policy -> "catalog-api-allow".equals(ManifestAudit.map(policy.get("metadata")).get("name")))
                .findFirst()
                .orElseThrow();
        Map<String, Object> denySpec = ManifestAudit.map(deny.get("spec"));
        Map<String, Object> allowSpec = ManifestAudit.map(allow.get("spec"));

        assertThat(ManifestAudit.strings(denySpec.get("policyTypes"))).containsExactly("Ingress", "Egress");
        assertThat(ManifestAudit.map(denySpec.get("podSelector"))).isEmpty();
        assertThat(ManifestAudit.strings(allowSpec.get("policyTypes"))).containsExactly("Ingress", "Egress");
        assertThat(ManifestAudit.maps(allowSpec.get("ingress"))).hasSize(1);
        assertThat(ManifestAudit.maps(allowSpec.get("egress"))).hasSize(2);
        assertThat(allowSpec.toString()).contains("ingress-nginx", "8080", "kube-dns", "5432");
    }

    @Test
    void serviceIngressConfigMapAndKustomizationAreWiredTogether() {
        Map<String, Object> service = find("Service", "catalog-api");
        Map<String, Object> ingress = find("Ingress", "catalog-api");
        Map<String, Object> configMap = find("ConfigMap", "catalog-api-config");
        Map<String, Object> deployment = find("Deployment", "catalog-api");
        Map<String, Object> container = ManifestAudit.maps(ManifestAudit.map(ManifestAudit.map(
                ManifestAudit.map(deployment.get("spec")).get("template")).get("spec")).get("containers")).getFirst();

        assertThat(ManifestAudit.map(service.get("spec")).get("selector")).isEqualTo(Map.of("app", "catalog-api"));
        assertThat(ingress.toString()).contains("catalog-api", "catalog.example.com");
        Map<String, String> configData = stringMap(configMap.get("data"));
        assertThat(configData).containsEntry("MANAGEMENT_ENDPOINT_HEALTH_PROBES_ENABLED", "true");
        assertThat(configData).containsEntry("SERVER_SHUTDOWN", "graceful");
        assertThat(configData).doesNotContainKeys("DB_PASSWORD", "JWT_SECRET");
        assertThat(container.get("envFrom").toString()).contains("catalog-api-config", "catalog-api-secrets");

        String kustomization = read("delivery/kubernetes/kustomization.yaml");
        assertThat(kustomization)
                .contains("namespace.yaml")
                .contains("deployment.yaml")
                .contains("networkpolicy.yaml")
                .doesNotContain("secret.example.yaml");
    }

    @Test
    void deploymentAuditReportsMissingProbesResourcesAndSecurity() {
        String bad = """
                apiVersion: apps/v1
                kind: Deployment
                metadata:
                  name: bad
                spec:
                  replicas: 1
                  selector:
                    matchLabels:
                      app: bad
                  template:
                    metadata:
                      labels:
                        app: bad
                    spec:
                      containers:
                        - name: bad
                          image: example/bad:latest
                          resources: {}
                """;
        Map<String, Object> deployment = ManifestAudit.map(new Yaml().load(bad));

        assertThat(ManifestAudit.auditDeployment(deployment))
                .contains("replicas must be at least 2")
                .contains("readinessProbe is required")
                .contains("resources.requests cpu and memory are required")
                .contains("container image must be pinned by digest")
                .contains("pod securityContext.runAsNonRoot must be true");
    }

    private static List<Map<String, Object>> loadDocuments() {
        List<Map<String, Object>> documents = new ArrayList<>();
        try {
            List<Path> files;
            try (var stream = Files.list(Path.of("delivery/kubernetes"))) {
                files = stream.filter(path -> path.toString().endsWith(".yaml")).sorted().toList();
            }
            for (Path file : files) {
                for (Object document : new Yaml().loadAll(Files.readString(file))) {
                    documents.add(ManifestAudit.map(document));
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
        return documents;
    }

    private static Map<String, Object> find(String kind, String name) {
        return findAll(kind).stream()
                .filter(document -> name.equals(ManifestAudit.map(document.get("metadata")).get("name")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing " + kind + "/" + name));
    }

    private static List<Map<String, Object>> findAll(String kind) {
        return DOCUMENTS.stream().filter(document -> kind.equals(document.get("kind"))).toList();
    }

    private static String read(String path) {
        try {
            return Files.readString(Path.of(path));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> stringMap(Object value) {
        return (Map<String, String>) value;
    }
}
