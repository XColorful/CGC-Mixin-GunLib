package dev.xcolorful.cgcmixin.gunlib.core.scripting.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.extension.GunExplosiveFragData;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.content.BulletEntityAPI;
import dev.xcolorful.cgcmixin.gunlib.core.feature.explosive.FragSystem;
import dev.xcolorful.cgcmixin.gunlib.core.mixin.TempExplodeCreateExplosionInvoker;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptBulletContext;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptLuaUtil;
import dev.xcolorful.cgcmixin.gunlib.core.scripting.ScriptPropertyModification;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.luaj.vm2.LuaTable;

import java.util.Objects;

/**
 * 子弹实体 API 实现（对应上游 {@code BulletEntityImpl}）
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "explode 调用 TempExplodeCreateExplosionInvoker#cgcm$invokeCreateExplosion，不丢弃子弹实体",
        "explode 配置表同时接受 CGC _ExplosionData 字段名（explode_damage 等）与 TaCZ 风格别名（damage/radius/knockback/destroy_block）",
        "triggers_script_modification 通过 ScriptPropertyModification 修改 explosion_damage/radius/knockback/destroy_block"
})
public class BulletEntityImpl extends EntityStatesImpl implements BulletEntityAPI {

    private final Entity bullet;

    public BulletEntityImpl(Entity bullet) {
        super(bullet);
        this.bullet = bullet;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ControlPanel control_panel() {
        if (this.bullet.level().isClientSide) {
            throw new UnsupportedOperationException("Bullet's control panel is not available at client side");
        }
        return new ControlPanelImpl();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Vector3d get_context_position() {
        return EntityStatesImpl.toJoml(ScriptBulletContext.getHitPosOrDefault(this.bullet));
    }

    @NeedHumanReview
    @PureAiGenerated
    private Vec3 contextPos() {
        return ScriptBulletContext.getHitPosOrDefault(this.bullet);
    }

    @NeedHumanReview
    @PureAiGenerated
    private @Nullable LivingEntity shooter() {
        if (this.bullet instanceof Projectile projectile
                && projectile.getOwner() instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public class ControlPanelImpl implements ControlPanel {

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void create_fragments() {
            FragSystem.createFragile(BulletEntityImpl.this.bullet, BulletEntityImpl.this.contextPos(), null, true);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void create_fragments(Vector3d pos) {
            Objects.requireNonNull(pos);
            FragSystem.createFragile(BulletEntityImpl.this.bullet, toVec3(pos), null, true);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void create_fragments(Vector3d pos, LuaTable config, boolean triggers_script_modification) {
            Objects.requireNonNull(pos);
            Objects.requireNonNull(config);
            JsonElement element = ScriptLuaUtil.lua2json(config);
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("create_fragments config must be a table");
            }
            JsonObject object = element.getAsJsonObject();
            GunExplosiveFragData data = GunExplosiveFragData.fromJson(object, "script.control_panel.create_fragments");
            FragSystem.createFragile(BulletEntityImpl.this.bullet, toVec3(pos), data, triggers_script_modification);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void explode() {
            explode0(BulletEntityImpl.this.contextPos(), null, true);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void explode(Vector3d pos) {
            Objects.requireNonNull(pos);
            explode0(toVec3(pos), null, true);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void explode(Vector3d pos, LuaTable config, boolean triggers_script_modification) {
            Objects.requireNonNull(pos);
            Objects.requireNonNull(config);
            JsonElement element = ScriptLuaUtil.lua2json(config);
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("explode config must be a table");
            }
            _ExplosionData data = parseExplosionData(element.getAsJsonObject());
            explode0(toVec3(pos), data, triggers_script_modification);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void discard() {
            BulletEntityImpl.this.bullet.discard();
        }

        @NeedHumanReview
        @PureAiGenerated
        private void explode0(Vec3 pos, @Nullable _ExplosionData explicitData, boolean triggersScriptModification) {
            _ExplosionData data = explicitData;
            if (data == null) {
                if (BulletEntityImpl.this.bullet instanceof IGunProjectile projectile) {
                    _ExplosionData configured = projectile.getExplosionData(BulletEntityImpl.this.bullet);
                    if (configured == null) {
                        return;
                    }
                    data = configured.copy();
                    data.setEnableExplode(true);
                } else {
                    return;
                }
            }
            if (triggersScriptModification) {
                LivingEntity shooter = BulletEntityImpl.this.shooter();
                float damage = (float) ScriptPropertyModification.modifyGunDouble(
                        BulletEntityImpl.this.bullet, shooter, "explosion_damage", data.getExplodeDamage());
                float radius = (float) ScriptPropertyModification.modifyGunDouble(
                        BulletEntityImpl.this.bullet, shooter, "explosion_radius", data.getExplodeScale());
                double knockback = ScriptPropertyModification.modifyGunDouble(
                        BulletEntityImpl.this.bullet, shooter, "explosion_knockback",
                        data.getEnableKnockback() ? 1.0D : 0.0D);
                double destroy = ScriptPropertyModification.modifyGunDouble(
                        BulletEntityImpl.this.bullet, shooter, "explosion_destroys_block",
                        data.getEnableWorldDestruction() ? 1.0D : 0.0D);
                data.setExplodeDamage(damage);
                data.setExplodeScale(radius);
                data.setEnableKnockback(knockback != 0.0D);
                data.setEnableWorldDestruction(destroy != 0.0D);
            }
            TempExplodeCreateExplosionInvoker.cgcm$invokeCreateExplosion(
                    BulletEntityImpl.this.bullet, pos, data);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Vec3 toVec3(Vector3d vec) {
        return new Vec3(vec.x, vec.y, vec.z);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static _ExplosionData parseExplosionData(JsonObject object) {
        _ExplosionData data = new _ExplosionData();
        data.setEnableExplode(bool(object, "enable_explode", true));
        data.setExplodeDamage((float) number(object, "explode_damage", number(object, "damage", 0.0D)));
        data.setExplodeScale((float) number(object, "explode_scale", number(object, "radius", 0.0D)));
        data.setMaxDelaySeconds((float) number(object, "max_delay_seconds", 30.0D));
        data.setEnableKnockback(bool(object, "enable_knockback", bool(object, "knockback", false)));
        data.setEnableWorldDestruction(bool(object, "enable_world_destruction",
                bool(object, "destroy_block", false)));
        return data;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean bool(JsonObject object, String key, boolean fallback) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            return fallback;
        }
        return element.getAsBoolean();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double number(JsonObject object, String key, double fallback) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            return fallback;
        }
        return element.getAsDouble();
    }
}
