module.exports = function (config) {
  config.set({
    customLaunchers: {
      ChromeHeadlessNoGpu: {
        base: 'ChromeHeadless',
        flags: [
          '--no-sandbox',
          '--disable-gpu',
          '--disable-software-rasterizer',
          '--disable-dev-shm-usage',
          '--disable-extensions',
          '--disable-background-networking'
        ]
      }
    }
  });
};
