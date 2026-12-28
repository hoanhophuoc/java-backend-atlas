package atlas.archsample.alpha;

import atlas.archsample.beta.internal.BetaInternal;

public class AlphaApi {

    public String call() {
        return new BetaInternal().ping();
    }
}
