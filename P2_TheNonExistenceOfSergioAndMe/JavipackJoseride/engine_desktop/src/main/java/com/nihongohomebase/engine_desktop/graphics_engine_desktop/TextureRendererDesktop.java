package com.nihongohomebase.engine_desktop.graphics_engine_desktop;

import com.nihongohomebase.engine.api.Color4_u8;
import com.nihongohomebase.engine.api.shape.Rect4_i16;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;

public class TextureRendererDesktop {
    BufferedImage bufferedImage = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);

    final float[] colorComponents = new float[]{ 1.0f, 1.0f, 1.0f, 1.0f };
    final float[] offsetComponents = new float[]{ 0.0f, 0.0f, 0.0f, 0.0f };

    RescaleOp tint = new RescaleOp(colorComponents, offsetComponents, null);

    /**
     * Dibuja una región de una imagen en el destino, aplicándole el tinte indicado.
     *
     * @param context contexto gráfico de destino
     * @param color color multiplicativo aplicado a la imagen
     * @param image imagen de origen
     * @param destination rectángulo de destino
     * @param source región de origen que se dibujará
     */
    public void fillTexture(
            GraphicsEngineDesktopContext context, Color4_u8 color, Image image, Rect4_i16 destination, Rect4_i16 source
    ) {
        // Handle resizing or initial creation of the temporal buffer safely
        if (bufferedImage.getWidth() != source.size.x || bufferedImage.getHeight() != source.size.y) {
            bufferedImage = new BufferedImage(source.size.x, source.size.y, BufferedImage.TYPE_INT_ARGB);
        }

        float r = (color.r & 0xFF) / 255.0f; // Red
        float g = (color.g & 0xFF) / 255.0f; // Green
        float b = (color.b & 0xFF) / 255.0f; // Blue
        float a = (color.a & 0xFF) / 255.0f; // Alpha
        if (colorComponents[0] != r || colorComponents[1] != g || colorComponents[2] != b || colorComponents[3] != a) {
            // Mutate the tint color values directly inside our existing class array
            colorComponents[0] = r;
            colorComponents[1] = g;
            colorComponents[2] = b;
            colorComponents[3] = a;
            tint = new RescaleOp(colorComponents, offsetComponents, null);
        }
        // Graphics contexts must still be created and disposed locally per frame
        Graphics2D temporalBuffer = bufferedImage.createGraphics();

        temporalBuffer.setComposite(AlphaComposite.Clear);
        temporalBuffer.fillRect(0, 0, source.size.x, source.size.y);
        temporalBuffer.setComposite(AlphaComposite.SrcOver);

        // Draw the new texture region into the reusable buffer
        temporalBuffer.drawImage(
                image,
                0, 0, source.size.x, source.size.y,
                source.pivot.x, source.pivot.y, source.pivot.x + source.size.x, source.pivot.y + source.size.y,
                null
        );
        temporalBuffer.dispose(); // Important: Dispose to commit changes to bufferedImage

        // Pass our pre-allocated bufferedImage directly into the filter.
        tint.filter(bufferedImage, bufferedImage);

        // Render final tinted asset to the main game/UI viewport context
        context.getGraphics().drawImage(
                bufferedImage,
                destination.pivot.x, destination.pivot.y,
                destination.size.x, destination.size.y,
                null
        );
    }
}
