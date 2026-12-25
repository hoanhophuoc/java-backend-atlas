package bible.archsample.beta;

import bible.archsample.alpha.internal.AlphaInternal;

public class BetaApi {

    public String call() {
        return new AlphaInternal().ping();
    }
}
