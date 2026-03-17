# Glyph Aquarium for Nothing Phone (3)

A dynamic Always-On Display (AOD) aquarium simulation utilizing the Nothing Glyph SDK for the Phone (3) rear light matrix.
This project brings a dynamic ecosystem consisting of multiple species (sharks, manta rays, squids, and more) reacting using procedural mathematics over a 25x25 LED matrix display.

## Files

- `GlyphAquarium.html`: Initial Web/JS prototype of the physics engine and state machine. Use this to simulate changes in logic without having to re-deploy.
- `GlyphMatrix-Example-Project/`: The base project structure.
- `GlyphAquariumDemo.kt`: The native Kotlin engine that maps the animations, creatures, bounds checking, and state logic to the Glyph SDK integers.
- `AnimationDemoService.kt`: Service class that hooks up `GlyphAquariumDemo` frame output to the Glyph hardware.

## How to Run

1. Open `GlyphMatrix-Example-Project` in Android Studio.
2. Build and deploy to a Nothing Phone (3) device.
3. Observe the aquarium on the back display.

## Development Notes

The rendering logic employs circular bounds checking at `radius = 12.37` (for our 25x25 array) to fit perfectly on the circular matrix. Character elements map dynamically to brightness arrays ranging from `0` to `255`.
