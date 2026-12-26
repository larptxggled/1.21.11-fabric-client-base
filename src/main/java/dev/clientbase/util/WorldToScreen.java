package dev.clientbase.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;

/** Converts positions in the world to positions on the screen, in real pixels (not GUI units). */
public final class WorldToScreen {
	private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
	private static Vec3 cameraPosition = Vec3.ZERO;

	/** A rectangle on the screen. */
	public record Box(int left, int top, int right, int bottom) {
	}

	private WorldToScreen() {
	}

	/** Called by LevelRendererMixin with the camera the world is drawn with this frame. */
	public static void capture(Matrix4f viewRotation, Matrix4f projection, Vec3 position) {
		projection.mul(viewRotation, VIEW_PROJECTION);
		cameraPosition = position;
	}

	/** The pixel at which a world position is visible, or null if it is behind the camera. */
	public static @Nullable Vector2f point(double x, double y, double z) {
		Vector4f clip = VIEW_PROJECTION.transform(new Vector4f(
				(float) (x - cameraPosition.x), (float) (y - cameraPosition.y), (float) (z - cameraPosition.z), 1));
		if (clip.w <= 0.05F) return null;

		var window = Minecraft.getInstance().getWindow();
		return new Vector2f(
				(clip.x / clip.w + 1) / 2 * window.getWidth(),
				(1 - clip.y / clip.w) / 2 * window.getHeight());
	}

	/** The rectangle around an entity, or null if it is not on the screen. */
	public static @Nullable Box box(Entity entity, float tickDelta) {
		// Entities move 20 times per second. This is where the entity is drawn in this frame.
		Vec3 offset = entity.getPosition(tickDelta).subtract(entity.position());
		AABB bounds = entity.getBoundingBox().move(offset);

		float left = Float.MAX_VALUE;
		float top = Float.MAX_VALUE;
		float right = -Float.MAX_VALUE;
		float bottom = -Float.MAX_VALUE;
		for (int corner = 0; corner < 8; corner++) {
			Vector2f point = point(
					(corner & 1) == 0 ? bounds.minX : bounds.maxX,
					(corner & 2) == 0 ? bounds.minY : bounds.maxY,
					(corner & 4) == 0 ? bounds.minZ : bounds.maxZ);
			if (point == null) return null;
			left = Math.min(left, point.x);
			top = Math.min(top, point.y);
			right = Math.max(right, point.x);
			bottom = Math.max(bottom, point.y);
		}

		var window = Minecraft.getInstance().getWindow();
		if (right < 0 || bottom < 0 || left > window.getWidth() || top > window.getHeight()) return null;
		return new Box(Math.round(left), Math.round(top), Math.round(right), Math.round(bottom));
	}
}
