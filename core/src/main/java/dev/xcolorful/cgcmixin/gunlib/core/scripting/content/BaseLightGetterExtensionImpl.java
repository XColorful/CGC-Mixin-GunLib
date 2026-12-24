package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.LightGetterExtension;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.LightHelper;
import net.minecraft.core.BlockPos;

/**
 * 光照获取默认实现（对应上游 {@code BaseLightGetterExtensionImpl}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {"未加载区块回退 -1（与上游一致）；实现接口自身声明的 10 个基础方法，向量重载由接口默认委托"})
public interface BaseLightGetterExtensionImpl extends LightGetterExtension {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_level_light_i(int x, int y, int z) {
        return this.gunsmithlib$internal$uniGetLight(new BlockPos(x, y, z), LightHelper.LightType.REALTIME);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_level_light_d(double x, double y, double z) {
        return this.gunsmithlib$internal$uniGetLight(BlockPos.containing(x, y, z), LightHelper.LightType.REALTIME);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_block_light_i(int x, int y, int z) {
        return this.gunsmithlib$internal$uniGetLight(new BlockPos(x, y, z), LightHelper.LightType.BLOCK);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_block_light_d(double x, double y, double z) {
        return this.gunsmithlib$internal$uniGetLight(BlockPos.containing(x, y, z), LightHelper.LightType.BLOCK);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_sky_light_i(int x, int y, int z) {
        return this.gunsmithlib$internal$uniGetLight(new BlockPos(x, y, z), LightHelper.LightType.SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_sky_light_d(double x, double y, double z) {
        return this.gunsmithlib$internal$uniGetLight(BlockPos.containing(x, y, z), LightHelper.LightType.SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_realtime_sky_light_i(int x, int y, int z) {
        return this.gunsmithlib$internal$uniGetLight(new BlockPos(x, y, z), LightHelper.LightType.REALTIME_SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_realtime_sky_light_d(double x, double y, double z) {
        return this.gunsmithlib$internal$uniGetLight(BlockPos.containing(x, y, z), LightHelper.LightType.REALTIME_SKY);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_theoretical_light_i(int x, int y, int z) {
        return this.gunsmithlib$internal$uniGetLight(new BlockPos(x, y, z), LightHelper.LightType.THEORETICAL);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    default int get_theoretical_light_d(double x, double y, double z) {
        return this.gunsmithlib$internal$uniGetLight(BlockPos.containing(x, y, z), LightHelper.LightType.THEORETICAL);
    }

    @NeedHumanReview
    @PureAiGenerated
    int gunsmithlib$internal$uniGetLight(BlockPos pos, LightHelper.LightType type);
}
