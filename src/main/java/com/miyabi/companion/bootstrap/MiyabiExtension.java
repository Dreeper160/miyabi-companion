package com.miyabi.companion.bootstrap;

import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.GameContextRegister;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.tool.ToolRegister;
import com.github.tartaricacid.touhoulittlemaid.ai.service.SerializerRegister;
import com.github.tartaricacid.touhoulittlemaid.ai.service.function.FunctionCallRegister;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension;
import com.github.tartaricacid.touhoulittlemaid.block.multiblock.MultiBlockManager;
import com.github.tartaricacid.touhoulittlemaid.client.animation.HardcodedAnimationManger;
import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.magic.MagicCastingAnimationManager;
import com.github.tartaricacid.touhoulittlemaid.client.overlay.MaidTipsOverlay;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.EntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.GeckoEntityMaidRenderer;
import com.github.tartaricacid.touhoulittlemaid.debug.target.DebugTarget;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.ExtraMaidBrainManager;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.edible.MaidEdibleBlockManager;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BackpackManager;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.data.TaskDataRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.item.control.BroomControlManager;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.crop.SpecialCropManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.meal.MaidMealManager;
import com.github.tartaricacid.touhoulittlemaid.inventory.chest.ChestManager;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.BaubleManager;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * Extension Touhou Little Maid de Miyabi.
 *
 * <p>TLM instancie cette classe par réflexion pendant {@code modApiInit}. Une exception non attrapée
 * ici interromprait l'initialisation des extensions : tout le constructeur est donc protégé.</p>
 *
 * <p>Seul paquet autorisé à importer TLM. Les méthodes sont vides en R1 ; chaque phase suivante
 * branchera un hook.</p>
 */
@LittleMaidExtension
public final class MiyabiExtension implements ILittleMaid {
    private static final Logger LOGGER = LogUtils.getLogger();

    public MiyabiExtension() {
        try {
            LOGGER.info("Miyabi extension loaded");
        } catch (RuntimeException e) {
            LOGGER.error("Miyabi extension failed to initialise", e);
        }
    }

    @Override
    public void bindMaidBauble(BaubleManager manager) {
    }

    @Override
    public void addMaidTask(TaskManager manager) {
        manager.add(MiyabiTask.INSTANCE);
    }

    @Override
    public void addMaidBackpack(BackpackManager manager) {
    }

    @Override
    public void addMultiBlock(MultiBlockManager manager) {
    }

    @Override
    public void addChestType(ChestManager manager) {
    }

    @Override
    public void addMaidMeal(MaidMealManager manager) {
    }

    @Override
    public void registerTaskData(TaskDataRegister register) {
        MaidProfiles.register(register);
    }

    @Override
    public void addExtraMaidBrain(ExtraMaidBrainManager manager) {
        manager.addExtraMaidBrain(new MaidBrain());
    }

    @Override
    public void registerChatBubble(ChatBubbleRegister register) {
    }

    @Override
    public void registerAIChatSerializer(SerializerRegister register) {
    }

    @Override
    public void registerAITool(ToolRegister register) {
    }

    @Override
    public void registerAIMaidContext(GameContextRegister register) {
    }

    @Override
    public void registerAIFunctionCall(FunctionCallRegister register) {
    }

    @Override
    public void registerBroomControl(BroomControlManager manager) {
    }

    @Override
    public void registerSpecialCropHandler(SpecialCropManager manager) {
    }

    @Override
    public void registerMaidEdibleBlock(MaidEdibleBlockManager manager) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addMaidTips(MaidTipsOverlay overlay) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addAdditionMaidLayer(EntityMaidRenderer renderer, EntityRendererProvider.Context context) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addAdditionGeckoMaidLayer(GeckoEntityMaidRenderer<? extends Mob> renderer, EntityRendererProvider.Context context) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addHardcodeAnimation(HardcodedAnimationManger manager) {
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerMagicCastingAnimation(MagicCastingAnimationManager manager) {
    }

    @Override
    public Collection<? extends Function<EntityMaid, List<DebugTarget>>> getMaidDebugTargets() {
        return List.of();
    }
}
