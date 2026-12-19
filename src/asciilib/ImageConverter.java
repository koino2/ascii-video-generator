package asciilib;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ImageConverter {

    public static char[] validCharacters = getValidCharacters(new File("assets/validCharacters.txt"));

    public static BufferedImage tempImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    public static Graphics tempGraphics = tempImage.createGraphics();

    public static Font font = new Font("Jetbrains Mono", Font.PLAIN, 13);

    public static String convertImageToRawAsciiMod(BufferedImage image, int xSize, int ySize){
        String[][] output = new String[ySize][xSize];

        // o(frames * xsize * ysize * characters * charX * charY * charX * charY)
        for (int y = 0; y < output.length; y++) {
            for (int x = 0; x < output[y].length; x++) {
                float xPercent = (float) x / output[y].length;
                float yPercent = (float) y / output.length;
                float x2Percent = (float) (x + 1) / output[y].length;
                float y2Percent = (float) (y + 1) / output.length;
                BufferedImage rawSubImage = image.getSubimage(
                        (int) (xPercent * image.getWidth()), (int) (yPercent * image.getHeight()),
                        (int) (x2Percent * image.getWidth()-xPercent * image.getWidth()), (int) (y2Percent * image.getHeight()-yPercent * image.getHeight())
                );

                BufferedImage subImage = new BufferedImage(rawSubImage.getWidth(), rawSubImage.getHeight(), BufferedImage.TYPE_INT_ARGB);
                subImage.createGraphics().drawImage(rawSubImage, 0, 0, subImage.getWidth(), subImage.getHeight(), null);

                int[][] subImagePixels = new int[subImage.getHeight()][subImage.getWidth()];
                int[] subImageData = ((DataBufferInt) subImage.getRaster().getDataBuffer()).getData();
                for (int copyY = 0; copyY < subImage.getHeight(); copyY++) {
                    for (int copyX = 0; copyX < subImage.getWidth(); copyX++) {
                        subImagePixels[copyY][copyX] = subImageData[copyY*subImage.getWidth() + copyX];
                    }
                }

                char bestCharacter = ' ';
                float bestSimilarity = -1;
                Color bestBG = new Color(0, 0, 0);
                Color bestFG = new Color(0, 0, 0);

                for (char character : validCharacters){
                    FontMetrics fm = tempGraphics.getFontMetrics(font);
                    int width = fm.stringWidth(String.valueOf(character));
                    int height = fm.getHeight();

                    BufferedImage characterImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                    Graphics characterGraphics = characterImage.createGraphics();

                    characterGraphics.drawString(String.valueOf(character), 0, characterImage.getHeight());

                    int[][] characterImagePixels = new int[characterImage.getHeight()][characterImage.getWidth()];
                    int[] characterImageData = ((DataBufferInt) characterImage.getRaster().getDataBuffer()).getData();
                    for (int copyY = 0; copyY < characterImage.getHeight(); copyY++) {
                        for (int copyX = 0; copyX < characterImage.getWidth(); copyX++) {
                            characterImagePixels[copyY][copyX] = characterImageData[copyY*characterImage.getWidth() + copyX];
                        }
                    }

                    int baseRGB = characterImagePixels[0][0];

                    List<Integer> bgColors = new ArrayList<>();
                    List<Integer> fgColors = new ArrayList<>();

                    for (int imgY = 0; imgY < characterImage.getHeight(); imgY++) {
                        for (int imgX = 0; imgX < characterImage.getWidth(); imgX++) {
                            int rgb = characterImagePixels[imgY][imgX];
                            if (rgb != baseRGB){
                                fgColors.add(rgb);
                            }
                            else {
                                bgColors.add(subImagePixels[imgY][imgX]);
                            }
                        }
                    }
                    int bgRSum = 0;
                    int bgGSum = 0;
                    int bgBSum = 0;
                    int fgRSum = 0;
                    int fgGSum = 0;
                    int fgBSum = 0;
                    for (Integer bgColor : bgColors) {
                        bgRSum += (bgColor >> 16) & 0xff;
                        bgGSum += (bgColor >> 8) & 0xff;
                        bgBSum += bgColor & 0xff;
                    }
                    int bgR = Math.round((float) bgRSum / bgColors.size());
                    int bgG = Math.round((float) bgGSum / bgColors.size());
                    int bgB = Math.round((float) bgBSum / bgColors.size());
                    for (Integer fgColor : fgColors) {
                        fgRSum += (fgColor >> 16) & 0xff;
                        fgGSum += (fgColor >> 8) & 0xff;
                        fgBSum += fgColor & 0xff;
                    }
                    int fgR = Math.round((float) fgRSum / fgColors.size());
                    int fgG = Math.round((float) fgGSum / fgColors.size());
                    int fgB = Math.round((float) fgBSum / fgColors.size());
                    Color avgBG = new Color(bgR, bgG, bgB);
                    Color avgFG = new Color(fgR, fgG, fgB);

                    characterGraphics.setColor(avgBG);
                    characterGraphics.fillRect(0, 0, characterImage.getWidth(), characterImage.getHeight());
                    characterGraphics.setColor(avgFG);
                    characterGraphics.drawString(String.valueOf(character), 0, characterImage.getHeight());

                    float similarity = ImageComparison.compare(subImage, characterImage);

                    if (similarity > bestSimilarity){
                        bestCharacter = character;
                        bestSimilarity = similarity;
                        bestBG = avgBG;
                        bestFG = avgFG;
                    }
                }

                if (x == 0) System.out.println(String.format("Rendering %.2f percent completed", yPercent*100));

                //System.out.println("BG: "+bestBG.getRGB()+", FG: "+bestBG.getRGB()+", Char: "+bestCharacter);
                //System.out.println(bestFG.getRed());
                output[y][x] = ColorLib.get24bitColorBackgroundString(bestBG) + ColorLib.get24bitColorForegroundString(bestFG) + bestCharacter;
            }
        }

        StringBuilder finalOutput = new StringBuilder();
        for (int y = 0; y < output.length; y++) {
            for (int x = 0; x < output[y].length; x++) {
                finalOutput.append(output[y][x]);
            }
            finalOutput.append(ColorLib.ansiReset);
            finalOutput.append("\n");
        }
        return finalOutput.toString();
    }

    public static String convertImageToRawASCII(BufferedImage image){
        int[] rawPixels = ((DataBufferInt)(image.getRaster().getDataBuffer())).getData();
        int[][] pixels = new int[image.getHeight()][image.getWidth()];
        for (int i = 0; i < rawPixels.length; i++) {
            pixels[Math.floorDiv(i, image.getWidth())][i % image.getWidth()] = rawPixels[i];
        }

        StringBuilder output = new StringBuilder();
        for (int y = 0; y < pixels.length; y++) {
            for (int x = 0; x < pixels[y].length; x++) {
                output.append(ColorLib.get24bitColorBackgroundString(new Color(pixels[y][x])));
                output.append(" ");
            }
            output.append(ColorLib.ansiReset);
            output.append("\n");
        }
        output.append(ColorLib.ansiReset);

        return output.toString();
    }

    public static String convertImageToASCII(BufferedImage image){
        Graphics orgGraphics = image.createGraphics();
        FontMetrics fm = orgGraphics.getFontMetrics(font);
        int fontX = fm.stringWidth(" ");
        int fontY = fm.getHeight();
        float fontRatio = (float) fontY / fontX;
        int x = image.getWidth();
        int y = (int) (image.getHeight() / fontRatio);
        System.out.println("fontX: "+fontX);
        System.out.println("fontY: "+fontY);
        System.out.println("X: "+x);
        System.out.println("Y: "+y);
        BufferedImage rescaledImage = new BufferedImage(x, y, BufferedImage.TYPE_INT_ARGB);
        Graphics g = rescaledImage.createGraphics();
        g.drawImage(image, 0, 0, x, y, null);
        return convertImageToRawASCII(rescaledImage);
    }

    public static String convertImageToASCII(BufferedImage image, int x, int y){
        BufferedImage rescaledImage = new BufferedImage(x, y, BufferedImage.TYPE_INT_ARGB);
        Graphics g = rescaledImage.createGraphics();
        g.drawImage(image, 0, 0, x, y, null);
        return convertImageToASCII(rescaledImage);
    }

    public static BufferedImage resizeImageFont(BufferedImage image){
        Graphics orgGraphics = image.createGraphics();
        FontMetrics fm = orgGraphics.getFontMetrics(font);
        int fontX = fm.stringWidth(" ");
        int fontY = fm.getHeight();
        float fontRatio = (float) fontY / fontX;
        int x = image.getWidth();
        int y = (int) (image.getHeight() / fontRatio);
        BufferedImage output = new BufferedImage(x, y, BufferedImage.TYPE_INT_ARGB);
        output.createGraphics().drawImage(image, 0, 0, x, y, null);

        System.out.println("Original size was X: "+image.getWidth()+" Y: "+image.getHeight()+", new size is X: "+x+" Y: "+y);
        return output;
    }

    public static char[] getValidCharacters(File file){
        List<Character> validCharacterList = new ArrayList<>();
        Scanner scanner = null;
        try {
            scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        while(scanner.hasNext()){
            char[] chars = scanner.next().toCharArray();
            for (int i = 0; i < chars.length; i++) {
                validCharacterList.add(chars[i]);
            }
        }

        char[] finalOutput = new char[validCharacterList.size()];
        for (int i = 0; i < finalOutput.length; i++) {
            finalOutput[i] = validCharacterList.get(i);
        }
        return finalOutput;
    }
}
