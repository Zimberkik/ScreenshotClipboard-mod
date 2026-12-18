package com.zimberkik.screenshotclipboard;

import net.minecraftforge.client.event.ScreenshotEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.swing.SwingUtilities; // ВАЖНО: для правильного копирования
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

@Mod("screenshotclipboard")
public class ScreenshotClipboardMod {
    public ScreenshotClipboardMod() {
        // Отключаем Headless режим (чтобы Java разрешила доступ к буферу)
        System.setProperty("java.awt.headless", "false");
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onScreenshot(ScreenshotEvent event) {
        File file = event.getScreenshotFile();
        if (file != null && file.exists()) {
            // Читаем файл в отдельном потоке, чтобы не вешать игру
            new Thread(() -> {
                try {
                    // Ждем 300мс, чтобы Windows 100% закрыл файл после записи
                    Thread.sleep(300);
                    final BufferedImage image = ImageIO.read(file);
                    
                    if (image != null) {
                        // ВАЖНО: Отправляем копирование в главный поток AWT
                        SwingUtilities.invokeLater(() -> {
                            try {
                                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageTransferable(image), null);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    private static class ImageTransferable implements Transferable {
        private final BufferedImage image;
        public ImageTransferable(BufferedImage image) { this.image = image; }
        @Override
        public DataFlavor[] getTransferDataFlavors() { return new DataFlavor[]{DataFlavor.imageFlavor}; }
        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) { return DataFlavor.imageFlavor.equals(flavor); }
        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!DataFlavor.imageFlavor.equals(flavor)) throw new UnsupportedFlavorException(flavor);
            return image;
        }
    }
}