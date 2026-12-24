package dev.xcolorful.cgcmixin.gunlib.core.scripting;

import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.gunlib.core.api.scripting.TextStyleBuilder;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3d;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.CoerceLuaToJava;

import java.util.UUID;

/**
 * {@code gunsmithlib} Lua 标准库（对应上游 {@code GunsmithLuaLib} / {@code ColorParser}）
 * <p>
 * 提供标识符、颜色、UUID、向量与文本样式构造工具；在 CGC 非严格沙箱中安装为全局表。
 */
@NeedHumanReview
@PureAiGenerated(comments = {
        "由 GunsmithLibLuaLibrary#install 在 F24 常量安装后调用，双端共享",
        "new_resource_location 支持 1 个参数（tryParse）或 2 个参数（namespace, path）",
        "new_vector3 / new_vector3d 与上游一致返回 org.joml.Vector3d（1 参数标量或 3 参数分量）"
})
public final class GunsmithLibStdlib {

    private GunsmithLibStdlib() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LuaTable createTable() {
        LuaTable table = new LuaTable();
        table.set("new_identifier", function(args -> newResourceLocation(args)));
        table.set("new_resource_location", function(args -> newResourceLocation(args)));
        table.set("new_color", function(args -> ColorParser.newColor(args)));
        table.set("int_color_from_rgb", function(args -> ColorParser.newColor(args).getRGB()));
        table.set("uuid_from_string", function(args -> UUID.fromString(args.checkjstring(1))));
        table.set("uuid_to_string", function(args ->
                CoerceLuaToJava.coerce(args.arg(1), UUID.class).toString()));
        table.set("new_vector3", function(GunsmithLibStdlib::newVector3d));
        table.set("new_vector3d", function(GunsmithLibStdlib::newVector3d));
        table.set("new_style_builder", function(args -> new TextStyleBuilder()));
        return table;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void install(LuaValue env) {
        if (env == null) {
            return;
        }
        LuaTable table = createTable();
        env.set("gunsmithlib", table);
        LuaValue pkg = env.get("package");
        if (!pkg.isnil()) {
            LuaValue loaded = pkg.get("loaded");
            if (!loaded.isnil()) {
                loaded.set("gunsmithlib", table);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object newResourceLocation(Varargs args) {
        if (args.narg() >= 2) {
            String namespace = args.checkjstring(1);
            String path = args.checkjstring(2);
            var parsedLocation = ResourceLocation.tryParse(namespace + ":" + path);
            if (parsedLocation == null) {
                throw new LuaError("Invalid resource location: " + namespace + ":" + path);
            }
            return parsedLocation;
        }
        var parsedLocation = ResourceLocation.tryParse(args.checkjstring(1));
        if (parsedLocation == null) {
            throw new LuaError("Invalid resource location: " + args.checkjstring(1));
        }
        return parsedLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object newVector3d(Varargs args) {
        if (args.narg() == 1) {
            double scalar = args.arg(1).checkdouble();
            return new Vector3d(scalar, scalar, scalar);
        }
        return new Vector3d(args.arg(1).checkdouble(), args.arg(2).checkdouble(), args.arg(3).checkdouble());
    }

    private interface Body {
        Object invoke(Varargs args);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static VarArgFunction function(Body body) {
        return new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                return CoerceJavaToLua.coerce(body.invoke(args));
            }
        };
    }
}
