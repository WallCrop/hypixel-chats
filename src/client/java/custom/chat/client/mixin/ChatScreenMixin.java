package custom.chat.client.mixin;

import custom.chat.client.ChatMode;
import custom.chat.client.ChatModeManager;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    @Shadow
    protected EditBox input;

    @Unique
    private Button normalButton;
    @Unique
    private Button partyButton;
    @Unique
    private Button guildButton;

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addChatModeButtons(CallbackInfo ci) {
        int buttonWidth = 60;
        int buttonHeight = 20;
        int spacing = 5;
        int startX = 5;
        int startY = this.height - 35;

        // Normal Chat Button
        normalButton = Button.builder(
                Component.literal("Normal"),
                button -> {
                    ChatModeManager.setMode(ChatMode.NORMAL);
                    updateButtonStates();
                    refocusInput();
                }
        ).bounds(startX, startY, buttonWidth, buttonHeight).build();

        // Party Chat Button
        partyButton = Button.builder(
                Component.literal("Party"),
                button -> {
                    ChatModeManager.setMode(ChatMode.PARTY);
                    updateButtonStates();
                    refocusInput();
                }
        ).bounds(startX + buttonWidth + spacing, startY, buttonWidth, buttonHeight).build();

        // Guild Chat Button
        guildButton = Button.builder(
                Component.literal("Guild"),
                button -> {
                    ChatModeManager.setMode(ChatMode.GUILD);
                    updateButtonStates();
                    refocusInput();
                }
        ).bounds(startX + (buttonWidth + spacing) * 2, startY, buttonWidth, buttonHeight).build();

        this.addRenderableWidget(normalButton);
        this.addRenderableWidget(partyButton);
        this.addRenderableWidget(guildButton);

        updateButtonStates();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onMouseClicked(MouseButtonEvent event, boolean handled, CallbackInfoReturnable<Boolean> cir) {
        // Check if clicking on our custom buttons
        if (event.button() == 0 && !handled) { // Left click and not already handled
            double mouseX = event.x();
            double mouseY = event.y();
            
            if (normalButton != null && normalButton.isMouseOver(mouseX, mouseY) && normalButton.active) {
                normalButton.playDownSound(this.minecraft.getSoundManager());
                ChatModeManager.setMode(ChatMode.NORMAL);
                updateButtonStates();
                refocusInput();
                cir.setReturnValue(true);
                return;
            }
            if (partyButton != null && partyButton.isMouseOver(mouseX, mouseY) && partyButton.active) {
                partyButton.playDownSound(this.minecraft.getSoundManager());
                ChatModeManager.setMode(ChatMode.PARTY);
                updateButtonStates();
                refocusInput();
                cir.setReturnValue(true);
                return;
            }
            if (guildButton != null && guildButton.isMouseOver(mouseX, mouseY) && guildButton.active) {
                guildButton.playDownSound(this.minecraft.getSoundManager());
                ChatModeManager.setMode(ChatMode.GUILD);
                updateButtonStates();
                refocusInput();
                cir.setReturnValue(true);
                return;
            }
        }
    }

    @Unique
    private void refocusInput() {
        if (input != null) {
            this.setFocused(input);
            input.setFocused(true);
        }
    }

    @Unique
    private void updateButtonStates() {
        if (normalButton != null && partyButton != null && guildButton != null) {
            ChatMode currentMode = ChatModeManager.getCurrentMode();
            normalButton.active = currentMode != ChatMode.NORMAL;
            partyButton.active = currentMode != ChatMode.PARTY;
            guildButton.active = currentMode != ChatMode.GUILD;
        }
    }
}
