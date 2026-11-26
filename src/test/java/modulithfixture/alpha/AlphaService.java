package modulithfixture.alpha;

import modulithfixture.beta.internal.BetaInternalHelper;

/**
 * Test fixture for {@code ModularityTests}: module "alpha" illegally depends on an internal
 * type of module "beta". Not a Spring component and outside {@code com.medassist}, so it is
 * never scanned or loaded by the application.
 */
public class AlphaService {

    private final BetaInternalHelper helper = new BetaInternalHelper();

    public String run() {
        return helper.help();
    }
}
