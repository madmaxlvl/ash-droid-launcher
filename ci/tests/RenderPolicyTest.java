import io.github.afsenovilla.ashdroid.launcher.RenderPolicy;
public final class RenderPolicyTest {
    static int checks;
    static void check(boolean condition) { if (!condition) throw new AssertionError(); checks++; }
    public static void main(String[] args) {
        check(!RenderPolicy.nativeBlitting("Adreno (TM) 740", true));
        check(RenderPolicy.textUploadFix("Adreno (TM) 740", false));
        check(RenderPolicy.nativeBlitting("Mali-G68", true));
        check(!RenderPolicy.textUploadFix("Mali-G68", false));
        check(!RenderPolicy.nativeBlitting("llvmpipe", false));
        check(RenderPolicy.textUploadFix("llvmpipe", true));
        check(RenderPolicy.nativeBlitting(null, true));
        check(!RenderPolicy.textUploadFix(null, false));
        System.out.println("Render policy: " + checks + " checks passed");
    }
}
