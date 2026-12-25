package bible.archsample.alpha;

import bible.archsample.beta.internal.BetaInternal;

public class AlphaApi {

    public String call() {
        return new BetaInternal().ping();
    }
}
