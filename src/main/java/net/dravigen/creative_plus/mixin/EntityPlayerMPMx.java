package net.dravigen.creative_plus.mixin;

import net.dravigen.creative_plus.items.CreativeSwordItem;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMx extends EntityPlayer {
	public EntityPlayerMPMx(World par1World, String par2Str) {
		super(par1World, par2Str);
	}
	
	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void onUpdate(CallbackInfo ci) {
		if (this.getHeldItem() != null &&
				this.getHeldItem().getItem() instanceof CreativeSwordItem &&
				this.isUsingItem()) {
			double var2 = 32;
			Vec3 var6 = this.getPosition(1).addVector(0, this.getEyeHeight(), 0);
			Vec3 var7 = this.getLook(1);
			Vec3 var8 = var6.addVector(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2);
			float var9 = 1.0f;
			List<Entity> var10 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this,
																					this.boundingBox.addCoord(var7.xCoord *
																													  var2,
																											  var7.yCoord *
																													  var2,
																											  var7.zCoord *
																													  var2)
																							.expand(var9, var9, var9));
			
			double var11 = 128;
			Entity pointedEntity = null;
			
			for (Entity entity : var10) {
				double var18;
				if (!entity.canBeCollidedWith()) continue;
				float var15 = entity.getCollisionBorderSize();
				AxisAlignedBB var16 = (entity).boundingBox.expand(var15, var15, var15);
				MovingObjectPosition var17 = var16.calculateIntercept(var6, var8);
				if (var16.isVecInside(var6)) {
					if (!(0.0 < var11) && var11 != 0.0) continue;
					pointedEntity = entity;
					var11 = 0.0;
					continue;
				}
				if (var17 == null || !((var18 = var6.distanceTo(var17.hitVec)) < var11) && var11 != 0.0) continue;
				if (entity == this.ridingEntity) {
					if (var11 != 0.0) continue;
					pointedEntity = entity;
					continue;
				}
				pointedEntity = entity;
				var11 = var18;
			}
			
			if (pointedEntity != null) {
				pointedEntity.setDead();
			}
		}
	}
}
