package asciilib;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.List;

public class ImageComparison {
    public static int comparisonScaleReduction = 10;

    public static float compare(BufferedImage imgA, BufferedImage imgB){
        int avgSize = (imgA.getWidth() + imgB.getWidth()) / 2;

        BufferedImage resizedA = new BufferedImage(avgSize/comparisonScaleReduction, avgSize/comparisonScaleReduction, BufferedImage.TYPE_INT_ARGB);
        BufferedImage resizedB = new BufferedImage(avgSize/comparisonScaleReduction, avgSize/comparisonScaleReduction, BufferedImage.TYPE_INT_ARGB);

        Graphics aGraphics = resizedA.getGraphics();
        aGraphics.drawImage(imgA, 0, 0, resizedA.getWidth(), resizedA.getHeight(), null);
        Graphics bGraphics = resizedB.getGraphics();
        bGraphics.drawImage(imgB, 0, 0, resizedB.getWidth(), resizedB.getHeight(), null);

        List<Float> avg = new ArrayList<>();

        int[][] resizedAPixels = new int[resizedA.getHeight()][resizedA.getWidth()];
        int[] resizedAData = ((DataBufferInt) resizedA.getRaster().getDataBuffer()).getData();
        for (int copyY = 0; copyY < resizedA.getHeight(); copyY++) {
            for (int copyX = 0; copyX < resizedA.getWidth(); copyX++) {
                resizedAPixels[copyY][copyX] = resizedAData[copyY*resizedA.getWidth() + copyX];
            }
        }

        int[][] resizedBPixels = new int[resizedB.getHeight()][resizedB.getWidth()];
        int[] resizedBData = ((DataBufferInt) resizedB.getRaster().getDataBuffer()).getData();
        for (int copyY = 0; copyY < resizedB.getHeight(); copyY++) {
            for (int copyX = 0; copyX < resizedB.getWidth(); copyX++) {
                resizedBPixels[copyY][copyX] = resizedBData[copyY*resizedB.getWidth() + copyX];
            }
        }

        for (int y = 0; y < resizedA.getHeight(); y++) {
            for (int x = 0; x < resizedA.getWidth(); x++) {
                int rgb1 = resizedAPixels[y][x];
                int rgb2 = resizedBPixels[y][x];
                int r1 = (rgb1 >> 16) & 0xff;
                int r2 = (rgb2 >> 16) & 0xff;
                int g1 = (rgb1 >> 8) & 0xff;
                int g2 = (rgb2 >> 8) & 0xff;
                int b1 = rgb1 & 0xff;
                int b2 = rgb2 & 0xff;

                int rd = Math.abs(r1 - r2);
                int gd = Math.abs(g1 - g2);
                int bd = Math.abs(b1 - b2);

                float averageDifference = (float) (rd + gd + bd) / 3;

                avg.add(1-(averageDifference / 255));
            }
        }

        float total = 0;
        for (float item : avg){
            total += item;
        }

        return total / avg.size();
    }
}
