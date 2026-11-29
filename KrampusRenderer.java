package pl.mroczneswieta.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.client.render.entity.state.ZombieEntityRenderState;
import net.minecraft.util.Identifier;
import pl.mroczneswieta.MroczneSwieta;

/** Model zombie + wlasna tekstura Krampusa (textures/entity/krampus.png, uklad 64x64). */
public class KrampusRenderer extends ZombieEntityRenderer {
    private static final Identifier TEXTURE = MroczneSwieta.id("textures/entity/krampus.png");

    public KrampusRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ZombieEntityRenderState state) {
        return TEXTURE;
    }
}
