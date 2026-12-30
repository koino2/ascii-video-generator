# Terminal image viewer
This is a java project that generates images in the video.

### Usage
First, download the executable file from the releases page on github.
TODO PUT THE LINK HEREE

Run the program from the terminal. It requires these three arguments:
- **File path**: The path of the image file, put within double quotes.  
Eg: "assets/test/testImage.jpg" for the default sample image <br><br>

- **Rendering Algorithm**: Choose whether you want to use **halfpixel** rendering or **characters** rendering.  
  #### halfpixel  
  Upper half characters (▀) are used to represent 2 pixels in a terminal character.
  This method is much faster and looks okay for photographs and pixel art
  To use this, put the second argument as "**halfpixel**"
  #### characters
  This method is much more complicated but can sometimes result in better looking results.  
  It uses various foreground characters with corresponding background and foreground colours, compares each generated character render with the corresponding subimage in the real target image and picks the best result.  
  Because it uses so many pixel comparisons on thousands or more iterations of entire images, this method takes a LOT longer to render than the other method.  
  To use this, put the second argument as "**characters**"  <br><br>

- **Scale reduction**: How many times smaller the generated image (in characters) is compared to the original image (in pixels).  
  Since each character in the terminal is roughly twice as high as how wide it is, the Y-axis scale reduction is DOUBLED.  
  For example, a 100x100 image, with this argument as "10" would result in a terminal image of dimentions 10x5 characters. (100 / 10, 100 / (10*2))  
  Keep this at a kind of high value so that the image is small enough to see in the terminal properly and it takes a reasonable time to render  

All together, the final command should be something like ```"assets/test/testImage.jpg" characters 50``` for a render of the sample image.

### Notes
- Order of the arguments **cannot** be changed
- Put ```help``` as the only argument for the help text
- Some older terminals do not support the 24 bit ANSI colour things that this project uses. Most modern terminals like Windows Terminal and Powershell should support it.
---

### AI disclosure
No AI was used in the making this project, and everything was independently researched and written.

### Attributions
- Sample photograph (```assets/test/testImage.jpg```) was taken from Unsplash:  
  https://unsplash.com/photos/a-modern-city-skyline-at-twilight-with-illuminated-skyscrapers-FO8HzgNQlB0  
  This does not come under this project's MIT license and remains subject to the Unsplash license.

### License
This project is licensed under the MIT license.  
The full license is present in the "```LICENSE.md```" file in the project root.