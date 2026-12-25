package bible.security;

import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SqlBookRepository {

    private final JdbcClient jdbc;

    public SqlBookRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    void initialize() {
        jdbc.sql("create table if not exists security_books (id varchar(40) primary key, title varchar(200) not null)")
                .update();
        if (jdbc.sql("select count(*) from security_books").query(Integer.class).single() == 0) {
            jdbc.sql("insert into security_books (id, title) values (:id, :title)")
                    .param("id", "b1").param("title", "Effective Java").update();
            jdbc.sql("insert into security_books (id, title) values (:id, :title)")
                    .param("id", "b2").param("title", "Clean Code").update();
        }
    }

    public List<String> findByTitle(String title) {
        return jdbc.sql("select title from security_books where title = :title")
                .param("title", title)
                .query(String.class)
                .list();
    }
}
