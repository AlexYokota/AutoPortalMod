package AutoPortal.modclass.patch;

import java.util.HashSet;
import AutoPortal.modclass.portal.AutoPortalLogic;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.mobs.Attacker;
import necesse.entity.mobs.PlayerMob;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = PlayerMob.class, name = "onDeath", arguments = {Attacker.class, HashSet.class})
public class AutoPortalDeathPatch {

    @Advice.OnMethodEnter
    public static void onEnter(@Advice.This PlayerMob player) {
        AutoPortalLogic.tryAutoPortal(player);
    }
}