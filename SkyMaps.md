When creating a texture like SunsetSky.dds, the engine expects a layout where all 6 faces of the cube (Right, Left, Top, Bottom, Front, Back) are mapped onto a single 2D image sheet. \
Here is an architectural map of how you should lay out your image elements in a graphics editor (like GIMP or Photoshop) before exporting it as a .dds cube map cubemap layout. \
       +----------+ \
       |    Top   | \
       |  (Zenith)| \
+------+------+------+------+ \
| Left | Front| Right| Back | \
+------+------+------+------+ \
|  Bottom     | \
|  (Nadir)    | \
+-------------+ \
## Textural Gradient Guide for a Sunset Skybox
To achieve a seamless sunset transition using this layout, coordinate your colors across the faces according to these directional rules: \
Cube FaceDominant Visual Elements \
Gradient FlowFrontThe Horizon Sun centerDeep crimson at the bottom, blending up into vibrant orange and brilliant yellow where the sun drops.Left / RightPeripheral skyDeep orange near the front edge, fading into a dusky, muted purple-blue toward the back edge.BackAnti-sunset twilightCool indigos, deep blues, and dark purples with a very dim, dark red line at the absolute bottom.Top (Zenith)Overhead sky vaultSmooth, dark gradient transition from deep royal blue (towards the back) to a soft violet (towards the front). \
Bottom (Nadir)Ground/Fog floor Usually a solid dark, desaturated color (like dark brown, navy, or black) to hide the bottom seam below your level geometry.

## How to Save/Export to .dds
1. Design the layout above as a standard 2D image (e.g., using $2048 \times 1536$ resolution where each square face is $512 \times 512$).
2. Open the file in an image editor with a DDS plugin.
3. Export and select Cube Map as the target type (instead of a 2D texture).
4. Select BC3 (DXT5) compression if your skybox contains alpha transparency channels, or BC1 (DXT1) if it is completely opaque.
5. Check Generate Mipmaps to prevent aliasing textures in the game engine at far distances.