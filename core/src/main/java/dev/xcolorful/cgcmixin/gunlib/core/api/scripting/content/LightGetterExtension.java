package dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import org.joml.Vector3d;
import org.joml.Vector3i;

/**
 * 光照查询扩展（对应上游 {@code LightGetterExtension}）
 * <p>
 * 未加载区域返回 {@code -1}。支持整数与浮点坐标。
 */
@NeedHumanReview
@PureAiGenerated
@SuppressWarnings("unused")
public interface LightGetterExtension {

    @NeedHumanReview
    @PureAiGenerated
    int get_level_light_i(int x, int y, int z);

    @NeedHumanReview
    @PureAiGenerated
    int get_level_light_d(double x, double y, double z);

    @NeedHumanReview
    @PureAiGenerated
    int get_block_light_i(int x, int y, int z);

    @NeedHumanReview
    @PureAiGenerated
    int get_block_light_d(double x, double y, double z);

    @NeedHumanReview
    @PureAiGenerated
    int get_sky_light_i(int x, int y, int z);

    @NeedHumanReview
    @PureAiGenerated
    int get_sky_light_d(double x, double y, double z);

    @NeedHumanReview
    @PureAiGenerated
    int get_realtime_sky_light_i(int x, int y, int z);

    @NeedHumanReview
    @PureAiGenerated
    int get_realtime_sky_light_d(double x, double y, double z);

    @NeedHumanReview
    @PureAiGenerated
    int get_theoretical_light_i(int x, int y, int z);

    @NeedHumanReview
    @PureAiGenerated
    int get_theoretical_light_d(double x, double y, double z);

    @NeedHumanReview
    @PureAiGenerated
    default int get_level_light_i(Vector3i pos) {
        return this.get_level_light_i(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_level_light_d(Vector3d pos) {
        return this.get_level_light_d(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_block_light_i(Vector3i pos) {
        return this.get_block_light_i(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_block_light_d(Vector3d pos) {
        return this.get_block_light_d(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_sky_light_i(Vector3i pos) {
        return this.get_sky_light_i(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_sky_light_d(Vector3d pos) {
        return this.get_sky_light_d(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_realtime_sky_light_i(Vector3i pos) {
        return this.get_realtime_sky_light_i(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_realtime_sky_light_d(Vector3d pos) {
        return this.get_realtime_sky_light_d(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_theoretical_light_i(Vector3i pos) {
        return this.get_theoretical_light_i(pos.x, pos.y, pos.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    default int get_theoretical_light_d(Vector3d pos) {
        return this.get_theoretical_light_d(pos.x, pos.y, pos.z);
    }
}
