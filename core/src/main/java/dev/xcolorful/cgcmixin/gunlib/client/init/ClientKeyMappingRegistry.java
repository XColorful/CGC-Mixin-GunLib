package dev.xcolorful.cgcmixin.gunlib.client.init;

import dev.xcolorful.cgcmixin.gunlib.client.input.BallisticComputerKey;
import dev.xcolorful.cgcmixin.gunlib.client.input.SwitchPartOrAmmoTypeKey;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.gunlib.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.init.registry.ClientInputCategory;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;

@NeedHumanReview
@PureAiGenerated
public class ClientKeyMappingRegistry {

    private static final ClientKeyMappingRegistry INSTANCE = new ClientKeyMappingRegistry();

    public static ClientKeyMappingRegistry get() {
        return INSTANCE;
    }

    private ClientKeyMappingRegistry() {
    }

    public void registerKeyMappings(Consumer<KeyMapping> register) {
        // shooter
        register.accept(BallisticComputerKey.get().getKeyMapping().get());
        register.accept(SwitchPartOrAmmoTypeKey.get().getKeyMapping().get());
    }

    @ApiStatus.AvailableSince("1.21.10")
    public void registerInputCategories(Consumer<String> register) {
        // 复用 CGC 的射手分类
        register.accept(ClientInputCategory.SHOOTER);
    }
}
