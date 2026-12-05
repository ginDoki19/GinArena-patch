package app.template.patches.fctv33

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal const val SIGNATURE_UTILS_CLASS = "Lcom/rblive/common/utils/SignatureUtils;"
internal const val SPLASH_ACTIVITY_CLASS = "Lcom/rblive/launcher/splash/SplashActivity;"

/** The stock signing certificate's SHA-1, compiled into `SignatureUtils.<clinit>`. */
internal const val STOCK_SIGNATURE = "0AD61B698455C4A4A56AF6875A398BD22AF5E92F"

/**
 * Matches `SignatureUtils.getSignature(Landroid/content/Context;)Z`.
 *
 * Anchored on the class name and descriptor only - deliberately no body filters.
 *
 * A body filter here would break the patch on its own output: once the body has been replaced the
 * `getPackageInfo(...)` string is gone, so re-applying the bundle to an APK it already patched would
 * fail to match instead of recognising its own work. Identity is established inside the patch by
 * [SignatureConstantFingerprint] and by the two reference guards; see `Fctv33SignaturePatch`.
 */
internal object SignatureCheckFingerprint : Fingerprint(
    definingClass = SIGNATURE_UTILS_CLASS,
    name = "getSignature",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Matches `SignatureUtils.<clinit>`, which assigns the expected certificate SHA-1 to `SIGNATURE`.
 *
 * Stock: `const-string v0, "0AD61B69…"` / `sput-object v0, …->SIGNATURE`. Used to prove that the
 * class this patch is about to rewrite really is the one that pins the stock certificate — the
 * constant itself is not edited.
 */
internal object SignatureConstantFingerprint : Fingerprint(
    definingClass = SIGNATURE_UTILS_CLASS,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string(STOCK_SIGNATURE),
    ),
)

/**
 * Matches `SplashActivity.onCreate(Bundle)`, the only caller of the check.
 *
 * The `"signature wrong"` log line lives here and nowhere else. This patch does not edit the method;
 * the fingerprint exists so the guard can prove the caller is still present and still shaped the way
 * it was when this patch was written.
 */
internal object SplashSignatureGuardFingerprint : Fingerprint(
    definingClass = SPLASH_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("signature wrong"),
    ),
)
