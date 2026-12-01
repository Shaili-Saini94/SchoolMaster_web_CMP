@file:OptIn(InternalResourceApi::class)

package web_schoolmaster.shared.generated.resources

import kotlin.OptIn
import kotlin.String
import kotlin.collections.MutableMap
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceContentHash
import org.jetbrains.compose.resources.ResourceItem

private const val MD: String = "composeResources/web_schoolmaster.shared.generated.resources/"

@delegate:ResourceContentHash(379_089_144)
internal val Res.drawable.compose_multiplatform: DrawableResource by lazy {
      DrawableResource("drawable:compose_multiplatform", setOf(
        ResourceItem(setOf(), "${MD}drawable/compose-multiplatform.xml", -1, -1),
      ))
    }

@delegate:ResourceContentHash(1_706_161_737)
internal val Res.drawable.login_illustration: DrawableResource by lazy {
      DrawableResource("drawable:login_illustration", setOf(
        ResourceItem(setOf(), "${MD}drawable/login_illustration.xml", -1, -1),
      ))
    }

@delegate:ResourceContentHash(-1_159_436_494)
internal val Res.drawable.user_icon: DrawableResource by lazy {
      DrawableResource("drawable:user_icon", setOf(
        ResourceItem(setOf(), "${MD}drawable/user_icon.xml", -1, -1),
      ))
    }

@InternalResourceApi
internal fun _collectCommonMainDrawable0Resources(map: MutableMap<String, DrawableResource>) {
  map.put("compose_multiplatform", Res.drawable.compose_multiplatform)
  map.put("login_illustration", Res.drawable.login_illustration)
  map.put("user_icon", Res.drawable.user_icon)
}
