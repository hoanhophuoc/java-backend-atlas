package atlas.archsample.beta;

import atlas.archsample.alpha.internal.AlphaInternal;

public class BetaApi {

    public String call() {
        return new AlphaInternal().ping();
    }
}
