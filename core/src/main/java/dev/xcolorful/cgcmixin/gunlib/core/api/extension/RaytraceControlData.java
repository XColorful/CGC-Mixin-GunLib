package dev.xcolorful.cgcmixin.gunlib.core.api.extension;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.resource.data.tag.RaytraceType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * {@code gunsmithlib_extension.raytrace_control} 数据
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：默认忽略标签 #tacz:bullet_ignore 映射为 CGC 穿透标签，未匹配时回退 CGC 全局方块过滤"})
public final class RaytraceControlData {

    private static final String DEFAULT_IGNORE = "#tacz:bullet_ignore";
    private static final ResourceLocation TACZ_BULLET_IGNORE = Objects.requireNonNull(ResourceLocation.tryParse("tacz:bullet_ignore"));

    private final String[] ignores;
    private final String[] obstructs;
    private final List<Matcher> ignoreMatchers;
    private final List<Matcher> obstructMatchers;

    private RaytraceControlData(String[] ignores, String[] obstructs) {
        this.ignores = ignores;
        this.obstructs = obstructs;
        this.ignoreMatchers = compile(ignores);
        this.obstructMatchers = compile(obstructs);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RaytraceControlData fromJson(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("gunsmithlib_extension.raytrace_control must be an object");
        }
        JsonObject object = element.getAsJsonObject();
        String[] ignores = ExtensionJson.getStringArray(object, "ignores", new String[]{DEFAULT_IGNORE});
        String[] obstructs = ExtensionJson.getStringArray(object, "obstructs", new String[0]);
        return new RaytraceControlData(ignores, obstructs);
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<String> getIgnoreList() {
        return List.of(this.ignores);
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<String> getObstructList() {
        return List.of(this.obstructs);
    }

    /**
     * 按 obstructs > ignores > CGC 默认过滤 的顺序判定方块是否应被射线忽略
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean shouldIgnore(BlockState state, Predicate<BlockState> fallback) {
        for (Matcher matcher : this.obstructMatchers) {
            if (matcher.matches(state)) {
                return false;
            }
        }
        for (Matcher matcher : this.ignoreMatchers) {
            if (matcher.matches(state)) {
                return true;
            }
        }
        return fallback.test(state);
    }

    private static List<Matcher> compile(String[] entries) {
        List<Matcher> result = new ArrayList<>(entries.length);
        for (String entry : entries) {
            if (entry == null || entry.isEmpty()) {
                continue;
            }
            if (entry.charAt(0) == '#') {
                ResourceLocation id = ResourceLocation.tryParse(entry.substring(1));
                if (id == null) {
                    continue;
                }
                TagKey<Block> tag = id.equals(TACZ_BULLET_IGNORE)
                        ? RaytraceType.BLOCK.getProjectilePassthrough()
                        : TagKey.create(Registries.BLOCK, id);
                result.add(new Matcher(tag, null));
            } else {
                ResourceLocation id = ResourceLocation.tryParse(entry);
                if (id == null) {
                    continue;
                }
                result.add(new Matcher(null, id));
            }
        }
        return List.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    private record Matcher(@Nullable TagKey<Block> tag, @Nullable ResourceLocation blockId) {
        boolean matches(BlockState state) {
            if (this.tag != null) {
                return state.is(this.tag);
            }
            if (this.blockId == null) {
                return false;
            }
            Block block = CustomGun.getMcRegistry().getBlock(this.blockId);
            return block != null && state.is(block);
        }
    }
}
