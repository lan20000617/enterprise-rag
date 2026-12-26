const { contextBridge } = require('electron')

contextBridge.exposeInMainWorld(
  'desktop',
  Object.freeze({
    isDesktop: true,
    platform: process.platform
  })
)
