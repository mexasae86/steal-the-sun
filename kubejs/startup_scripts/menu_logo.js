// Логотип пака в главном меню. Место под ванильный логотип слишком низкое (44 px),
// поэтому minecraft.png и edition.png прозрачные, а наш логотип рисуется здесь.
if (Platform.isClientEnvironment()) {
  let $TitleScreen = Java.loadClass('net.minecraft.client.gui.screens.TitleScreen')
  let $Minecraft = Java.loadClass('net.minecraft.client.Minecraft')
  let LOGO = 'steal-the-sun:textures/gui/logo.png'
  let W = 113
  let H = 106

  NativeEvents.onEvent('net.neoforged.neoforge.client.event.ScreenEvent$Render$Post', event => {
    if (!(event.screen instanceof $TitleScreen)) return
    let gui = event.guiGraphics
    let scale = $Minecraft.getInstance().window.guiScale
    // Кнопки начинаются на height / 4 + 32. Целый масштаб, чтобы пиксели были ровными.
    let room = Math.floor((event.screen.height / 4 + 32) * scale)
    let k = Math.max(1, Math.floor((room - 8 * scale) / H))
    let x = Math.floor((event.screen.width * scale - W * k) / 2)
    let y = Math.floor((room - H * k) / 2)
    gui.pose().pushPose()
    gui.pose().scale(1 / scale, 1 / scale, 1)
    gui.blit(LOGO, x, y, W * k, H * k, 0, 0, W, H, W, H)
    gui.pose().popPose()
  })
}
