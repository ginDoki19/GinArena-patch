package app.template.patches.wps

import app.morphe.patcher.patch.BytecodePatchContext
import java.security.MessageDigest

// Opcode-shape baseline of all 17 methods this patch can edit, from the verified
// 26.11.1 b1651 stock APK. This is a conservative legacy-state guard, not a
// cryptographic identity check or a complete code equivalence test.
private val stockShapes = listOf(
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "getAllMemberList()Ljava/util/ArrayList;", "901fff6ceb2a212c890c0abd91673726caee5af6338ad3fbd1b5deea6d88cae1"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "checkFromCache(Ljava/lang/String;)Z", "60aa9cb724bd1f16c93ff8098ffe9945b060653f38470beed5c9861eca387803"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "getMemberLevel()Ljava/lang/String;", "b029678d94189dac19e970ca46b98fde05679d92669f983002c0003d32a85d8d"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "isBasicVip()Z", "370114ae000e621401aefec4c27dd7afa14487643fccd85b41859f9f5bb58711"),
    Triple("Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;", "isSeniorVip()Z", "370114ae000e621401aefec4c27dd7afa14487643fccd85b41859f9f5bb58711"),
    Triple("Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;", "d()Z", "4618d833f27afdfa2f73ca196b40adacefdaa848f7b04d1c7d1a85fe99dab57f"),
    Triple("Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;", "e(Ljava/lang/String;)Z", "50473eb7bf71908d062a4f15863fc63241b7bf4e55916421b728013e60ced594"),
    Triple("Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;", "f()Z", "204721232a4da5aa31799f1125c33df3e5251f669a0d5efa9f29778ca4c1d7b6"),
    Triple("Lcn/wps/moffice/vas/privilege/biz/interceptor/PrivilegeInterceptor;", "a(Lcn/wps/moffice/vas/privilege/intercept/InterceptorChain;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "013a090af12497e34e17b230d92ca6968b2fef9ceb40d02d77ba3991be030446"),
    Triple("Lcn/wps/moffice/KEnVasAssembly;", "hasPremiumVipPrivilege()Z", "2e36140764df4d295349bc9a322d6e8327afb47206562a0f3d103ff9d5dcc54f"),
    Triple("Lcn/wps/moffice/KEnVasAssembly;", "isPremiumVipMember()Z", "4618d833f27afdfa2f73ca196b40adacefdaa848f7b04d1c7d1a85fe99dab57f"),
    Triple("Lcn/wps/moffice/KEnVasAssembly;", "isProVipMember()Z", "4618d833f27afdfa2f73ca196b40adacefdaa848f7b04d1c7d1a85fe99dab57f"),
    Triple("Lcn/wps/moffice/MofficeDelegateImpl;", "isAdPrivilege()Z", "aa41e3d1b6757468a0ad344108e65398c5f180f3d1acc75aeab36806ed025a97"),
    Triple("Ls74;", "run()V", "a095f8c37deb974efcc682adbd72143d72a8ecaa16af71c8195f515e02a00349"),
    Triple("Lcn/wps/moffice/firebase/SignatureUtils;", "a(Landroid/content/Context;)Z", "410b487a73b9132d51df9b4d11a0eb8f317c3874a3e868fb36aa0ea8ce8449d6"),
    Triple("Lcn/wps/moffice/common/ADUtil;", "l()Z", "02effb82dbd00de8cf35b4ec85e678311775351773193adeae3735393f0674a1"),
    Triple("Lcn/wps/moffice/common/upgradetipsbar/UpgradeOrExpandTipsBarProcessor;", "e(Landroid/os/Bundle;Lcn/wps/moffice/common/tooltip/CheckShowCallback;)V", "78cd13c720aa54d147c5b9ad5f120695a28b4004cd9893ea65d8a30eae9b17ec"),
 )

private fun BytecodePatchContext.wpsShapesMatch(shapes: List<Triple<String, String, String>>): Boolean = try {
    shapes.all { (owner, signature, expected) ->
        val cls = classDefByOrNull(owner) ?: return@all false
        val candidates = cls.methods.filter { method ->
            val descriptor = method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType
            descriptor == signature
        }.toList()
        if (candidates.size != 1) return@all false
        val impl = candidates.single().implementation ?: return@all false
        val text = buildString {
            for (instruction in impl.instructions) append(instruction.opcode.name).append(':').append(instruction.codeUnits).append(';')
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        digest == expected
    }
} catch (_: Throwable) { false }

internal fun BytecodePatchContext.wpsPremiumStockShapesMatch() = wpsShapesMatch(stockShapes)

internal fun BytecodePatchContext.wpsMicrogStockShapesMatch() = wpsShapesMatch(listOf(
    Triple("Lcom/google/android/gms/common/GooglePlayServicesUtilLight;", "ensurePlayServicesAvailable(Landroid/content/Context;I)V", "80ff02cc3025414ba88ea1de4725a28c15daf73ba055fdaedfeec9f253a646b9"),
    Triple("Lcom/google/android/gms/common/GooglePlayServicesUtilLight;", "isGooglePlayServicesAvailable(Landroid/content/Context;I)I", "3062497fe7743675bebaf38daf4282b35292fd14b1d189fe8e45a2714333f598"),
))
