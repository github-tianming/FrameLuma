package com.gouying.app.device

import org.json.JSONArray
import org.json.JSONObject

/**
 * 解析 `assets/content/oneplus11.json` → [DeviceProfile]（tasks 3.1 / 3.2）。
 *
 * 校验口径（缺字段 / 来源不存在都直接抛异常，由 [DeviceProfileCatalog.fromAssets] 兜底）：
 * - 每个事实对象的 `source` 必须能在顶层 `sources` 表中找到；
 * - 三颗镜头的必备字段（角色 / 等效焦距 / 光圈 / 视场角）不可为空；
 * - 视频规格必须包含 slowMotion / movieMode / timeLapse / multiView 四项。
 */
object DeviceProfileJson {

    fun parse(json: String): DeviceProfile {
        val root = JSONObject(json)
        val sources = parseSources(root.getJSONObject("sources"))
        fun sourceOf(obj: JSONObject, where: String): SpecSource {
            val id = obj.optString("source", "")
            return sources[id] ?: throw IllegalArgumentException("$where 引用了不存在的来源：'$id'")
        }

        val lenses = root.getJSONArray("lenses").mapObjects { obj, index ->
            parseLens(obj, "lenses[$index]", { obj, where -> sourceOf(obj, where) })
        }
        require(lenses.size == 3) { "oneplus11.json 应包含 3 颗后置镜头，实际 ${lenses.size}" }

        val modes = root.getJSONArray("modes").mapObjects { obj, index ->
            val where = "modes[$index]"
            CameraModeEntry(
                id = obj.getString("id"),
                label = obj.getString("label"),
                source = sourceOf(obj, where),
            )
        }
        val features = root.getJSONArray("features").mapObjects { obj, index ->
            val where = "features[$index]"
            ProfileFeature(
                id = obj.getString("id"),
                label = obj.getString("label"),
                source = sourceOf(obj, where),
            )
        }
        val disputes = root.optJSONArray("disputes")?.mapObjects { obj, index ->
            val where = "disputes[$index]"
            ProfileDispute(
                field = obj.getString("field"),
                adopted = obj.getString("adopted"),
                rejected = obj.stringOrNull("rejected"),
                reason = obj.getString("reason"),
                source = sourceOf(obj, where),
            )
        } ?: emptyList()

        val chipset = root.optJSONObject("chipset")?.let { obj ->
            ProfileFact(value = obj.getString("value"), source = sourceOf(obj, "chipset"))
        }
        val system = root.optJSONObject("system")?.let { obj ->
            SystemSpec(
                launch = obj.getString("launch"),
                maxSupported = obj.getString("maxSupported"),
                source = sourceOf(obj, "system"),
            )
        }
        val zoom = root.optJSONObject("zoom")?.let { obj ->
            ZoomSpec(
                opticalZoom = obj.getDouble("opticalZoom"),
                maxDigitalZoom = obj.getDouble("maxDigitalZoom"),
                source = sourceOf(obj, "zoom"),
            )
        }
        val video = root.optJSONObject("video")?.let { obj -> parseVideo(obj, { obj, where -> sourceOf(obj, where) }) }

        return DeviceProfile(
            id = root.getString("id"),
            curated = root.getBoolean("curated"),
            brand = root.getString("brand"),
            manufacturer = root.optString("manufacturer", ""),
            marketingName = root.getString("marketingName"),
            tagline = root.optString("tagline", ""),
            modelCodes = root.getStringList("modelCodes"),
            deviceCodes = root.optJSONArray("deviceCodes")?.toStringList() ?: emptyList(),
            sources = sources,
            chipset = chipset,
            system = system,
            lenses = lenses,
            zoom = zoom,
            video = video,
            modes = modes,
            features = features,
            disputes = disputes,
            editorialNotes = root.optJSONArray("editorialNotes")?.toStringList() ?: emptyList(),
            referenceRanges = null,
        )
    }

    private fun parseLens(
        obj: JSONObject,
        where: String,
        sourceOf: (JSONObject, String) -> SpecSource,
    ): LensProfile {
        val role = try {
            LensRole.valueOf(obj.getString("role"))
        } catch (error: IllegalArgumentException) {
            throw IllegalArgumentException("$where.role 非法：${obj.optString("role")}", error)
        }
        val single = obj.doubleOrNull("focalLengthEquivalentMm")
        val range = obj.optJSONArray("focalLengthEquivalentRangeMm")?.let { arr ->
            require(arr.length() == 2) { "$where.focalLengthEquivalentRangeMm 必须是 [min, max]" }
            arr.getDouble(0)..arr.getDouble(1)
        }
        require(single != null || range != null) { "$where 缺少等效焦距（focalLengthEquivalentMm 或 focalLengthEquivalentRangeMm）" }
        val zoomType = try {
            ZoomType.valueOf(obj.getString("zoomType"))
        } catch (error: IllegalArgumentException) {
            throw IllegalArgumentException("$where.zoomType 非法：${obj.optString("zoomType")}", error)
        }
        return LensProfile(
            id = obj.getString("id"),
            role = role,
            roleLabel = obj.getString("roleLabel"),
            sensor = obj.getString("sensor"),
            megapixels = obj.intOrNull("megapixels"),
            sensorSize = obj.stringOrNull("sensorSize"),
            pixelSizeMicrons = obj.doubleOrNull("pixelSizeMicrons"),
            aperture = obj.getDouble("aperture"),
            focalLengthEquivalentMm = single,
            focalLengthEquivalentRangeMm = range,
            focalLengthLabel = obj.getString("focalLengthLabel"),
            focalLengthVerified = obj.getBoolean("focalLengthVerified"),
            fieldOfViewDegrees = obj.getDouble("fieldOfViewDegrees"),
            lensElements = obj.stringOrNull("lensElements"),
            hasOis = obj.booleanOrNull("hasOis"),
            hasAutofocus = obj.getBoolean("hasAutofocus"),
            autofocusType = obj.stringOrNull("autofocusType"),
            sensorType = obj.stringOrNull("sensorType"),
            opticalZoom = obj.getDouble("opticalZoom"),
            zoomType = zoomType,
            supportsHighRes = obj.optBoolean("supportsHighRes", false),
            macroMinDistanceCm = obj.doubleOrNull("macroMinDistanceCm"),
            source = sourceOf(obj, where),
            note = obj.stringOrNull("note"),
        )
    }

    private fun parseVideo(
        obj: JSONObject,
        sourceOf: (JSONObject, String) -> SpecSource,
    ): VideoSpecs {
        fun list(key: String): List<VideoProfile> {
            val array = obj.getJSONArray(key)
            require(array.length() > 0) { "video.$key 不能为空" }
            return array.mapObjects { item, index ->
                val where = "video.$key[$index]"
                val fpsArray: JSONArray = item.getJSONArray("fps")
                val fps = (0 until fpsArray.length()).map { fpsArray.getInt(it) }
                VideoProfile(
                    resolution = item.getString("resolution"),
                    fps = fps,
                    source = sourceOf(item, where),
                )
            }
        }
        return VideoSpecs(
            recording = list("recording"),
            slowMotion = list("slowMotion"),
            movieMode = list("movieMode"),
            timeLapse = list("timeLapse"),
            multiView = list("multiView"),
            stabilization = obj.stringOrNull("stabilization"),
            source = sourceOf(obj, "video"),
        )
    }

    private fun parseSources(obj: JSONObject): Map<String, SpecSource> {
        val result = linkedMapOf<String, SpecSource>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val id = keys.next()
            val item = obj.getJSONObject(id)
            result[id] = SpecSource(
                id = id,
                label = item.getString("label"),
                url = item.getString("url"),
                verified = item.getBoolean("verified"),
            )
        }
        return result
    }

    private inline fun <T> JSONArray.mapObjects(transform: (JSONObject, Int) -> T): List<T> =
        (0 until length()).map { index -> transform(getJSONObject(index), index) }

    private fun JSONArray.toStringList(): List<String> = (0 until length()).map { getString(it) }

    private fun JSONObject.getStringList(key: String): List<String> {
        val array = optJSONArray(key) ?: return emptyList()
        return array.toStringList()
    }

    private fun JSONObject.stringOrNull(key: String): String? = if (!has(key) || isNull(key)) null else getString(key)

    private fun JSONObject.doubleOrNull(key: String): Double? = if (!has(key) || isNull(key)) null else getDouble(key)

    private fun JSONObject.intOrNull(key: String): Int? = if (!has(key) || isNull(key)) null else getInt(key)

    private fun JSONObject.booleanOrNull(key: String): Boolean? = if (!has(key) || isNull(key)) null else getBoolean(key)
}
