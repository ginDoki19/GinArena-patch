/*
 * Copyright 2025 Morphe.
 * https://github.com/MorpheApp/morphe-patches-template
 */

package app.template.patches.shared.patching

import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * A message that explains a re-apply refusal, whatever form the refusal took.
 *
 * Patches here refuse a second run in four different ways, and three of them say something a user
 * cannot act on: "Failed to match the fingerprint", or a complaint about a layout that is only
 * unexpected because *this patch* changed it. A shared vocabulary makes the cause obvious.
 */
internal const val ALREADY_PATCHED_HINT =
    "If this APK was patched before, that is the cause: patch the stock APK instead. " +
        "Re-applying a patch that is already present is refused rather than doubled."

/**
 * Refuses to patch an APK that already carries this patch.
 *
 * The pin/arrange patch inserts hooks at fixed offsets, so it cannot tell an unpatched method from
 * one it has already patched. Running it twice injects the extension twice into the same method and
 * puts two copies in the APK. The hook call itself is the evidence: it only exists if this patch (or
 * a bundle carrying it) has already run.
 *
 * Applying *different* patches to an already-patched APK stays supported; only re-applying the same
 * one is refused.
 *
 * @param method the method this patch is about to inject into.
 * @param extensionOwner the extension class the hook calls, e.g.
 *   `"app/template/extension/playfy/Pins"` — matched as `L<extensionOwner>;`.
 */
internal fun checkNotAlreadyPatched(method: Method, extensionOwner: String) {
    val hookClass = "L$extensionOwner;"
    val already = method.implementation?.instructions?.any { insn ->
        (insn as? ReferenceInstruction)
            ?.reference
            ?.let { it is MethodReference && it.definingClass == hookClass }
            ?: false
    } ?: false
    check(!already) {
        "This APK already has the category pinning patch applied. Patching it again would insert " +
            "the same hooks a second time. Patch the stock APK instead, or apply a different patch."
    }
}
