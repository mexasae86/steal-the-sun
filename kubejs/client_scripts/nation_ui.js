// Передает данные из server_scripts/nation_ui.js экранам нации (наш мод sts_nation_ui)
const $NationData = Java.loadClass('dev.sts.nationui.ServerData')

NetworkEvents.dataReceived('sts_nation_ui', event => $NationData.set(event.data.getString('json')))
