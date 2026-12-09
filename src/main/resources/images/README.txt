The game's pictures. Any missing picture is drawn as a simple shape, so the game runs without them.

images/player.png          the orange fisher on the dock (120 x 180; the rod hand is at x 104, y 92)
images/Fish/<file>.png     one picture per fish; the file name is the one passed to the Fish
                           constructor, for example images/Fish/carp.png for new Carp().
                           The simpler species use 00.png to 29.png. Square sprites stay square
                           when drawn; wide sprites keep their own shape instead of stretching.
images/FishRarity/         generic CommonFish, RareFish, SRFish and SSRFish pictures shown during
                           the minigame so the species stays hidden until it is caught.
images/ui/                 lake screen icons: bait_normal, bait_rare, bait_super, plus (shop), coin (points),
                           home (menu), book (collection), hourglass (timer), bobber.
                           The five bait slots reuse the three bait pictures.

All of these were drawn by tools/gen_icons.py (Python 3 + Pillow):
    python3 tools/gen_icons.py src/main/resources/images
To add a fish picture, add one fish("name.png", body colour, belly colour, fin colour, ...) line to that
script and run it again, or drop in your own PNG.

Use PNG with a transparent background. Fish face left (the head on the left, the tail on the right).
