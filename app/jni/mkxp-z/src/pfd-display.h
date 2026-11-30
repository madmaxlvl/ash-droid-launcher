#ifndef PFD_DISPLAY_H
#define PFD_DISPLAY_H
#include <algorithm>
struct PfdViewport { int x, y, width, height; };
// Physical output rectangle; game resolution remains independent from its window.
inline PfdViewport pfdViewport(int gameW, int gameH, int outputW, int outputH, bool fit) {
    if (gameW <= 0 || gameH <= 0 || outputW <= 0 || outputH <= 0) return {0, 0, 0, 0};
    if (!fit) return {0, 0, outputW, outputH};
    double factor = std::min(static_cast<double>(outputW) / gameW, static_cast<double>(outputH) / gameH);
    int width = std::min(outputW, static_cast<int>(gameW * factor + 0.5));
    int height = std::min(outputH, static_cast<int>(gameH * factor + 0.5));
    return {(outputW - width) / 2, (outputH - height) / 2, width, height};
}
#endif
