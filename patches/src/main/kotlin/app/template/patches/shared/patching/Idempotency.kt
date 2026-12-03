/*
 * Copyright 2025 Morphe.
 * https://github.com/MorpheApp/morphe-patches-template
 */

package app.template.patches.shared.patching

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * True when this APK already carries this patch.
 *
 * The pin/arrange patch inserts hooks at fixed offsets, so it cannot tell an unpatched method from
 * one it has already patched: running it twice would inject the extension twice into the same method
 * and put two copies in the APK. The hook call itself is the evidence - it only exists if this patch
 * (or a bundle carrying it) has already run.
 *
 * Callers use this to return early rather than to fail. Re-running the whole bundle over its own
 * output, and adding a patch to an already-patched APK, are both normal workflows; neither should
 * abort in the user's face over work that is already done.
 *
 * @param method the method this patch is about to inject into.
 * @param extensionOwner the extension class the hook calls, e.g.
 *   `"app/template/extension/playfy/Pins"` - matched as `L<extensionOwner>;`.
 */
internal fun alreadyPatched(method: Method, extensionOwner: String): Boolean {
    val hookClass = "L$extensionOwner;"
    return method.implementation?.instructions?.any { insn ->
        (insn as? ReferenceInstruction)
            ?.reference
            ?.let { it is MethodReference && it.definingClass == hookClass }
            ?: false
    } ?: false
}

/**
 * True when [className] already looks like this bundle has patched it.
 *
 * The `native-lib` load in a DataHelper-style `<clinit>` is the anchor the ad patches key on. Once
 * that load has been removed there is nothing left to match, so the *absence* of the fingerprint is
 * the evidence that the patch is already in place - not a malformed APK.
 *
 * Deliberately conservative: it answers "has this run before?" for a class we know by name, and says
 * nothing about an APK where the class is missing for some other reason. Callers still resolve their
 * fingerprints afterwards and will fail loudly if the class is genuinely absent.
 */
internal fun BytecodePatchContext.apkAlreadyPatched(className: String): Boolean {
    val clinit = classDefByOrNull(className)
        ?.methods
        ?.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() }
        ?: return false
    val loadsNativeLib = clinit.implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == "Ljava/lang/System;" && ref.name == "loadLibrary"
    } ?: false
    return !loadsNativeLib
}
