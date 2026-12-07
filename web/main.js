const path = require("node:path");
const { pathToFileURL } = require("node:url");
const {
  app,
  BrowserWindow,
  dialog,
  Menu,
  net,
  protocol,
  shell
} = require("electron");

const APP_ROOT = path.resolve(__dirname);
const APP_URL = "app://droneforge/index.html";
let mainWindow = null;

app.setName("DroneForge");
app.setPath("userData", path.join(app.getPath("appData"), "DroneForge"));

protocol.registerSchemesAsPrivileged([
  {
    scheme: "app",
    privileges: {
      standard: true,
      secure: true,
      supportFetchAPI: true,
      allowServiceWorkers: true
    }
  }
]);

function registerAppProtocol() {
  protocol.handle("app", (request) => {
    const requestUrl = new URL(request.url);
    if (requestUrl.hostname !== "droneforge") {
      return new Response("Not found", { status: 404 });
    }

    let pathname;
    try {
      pathname = decodeURIComponent(requestUrl.pathname);
    } catch (error) {
      console.error("Invalid app URL:", error);
      return new Response("Bad request", { status: 400 });
    }

    const requestPath = pathname === "/" ? "/index.html" : pathname;
    const filePath = path.resolve(APP_ROOT, `.${requestPath}`);
    const relativePath = path.relative(APP_ROOT, filePath);
    if (relativePath === ".."
        || relativePath.startsWith(`..${path.sep}`)
        || path.isAbsolute(relativePath)) {
      return new Response("Forbidden", { status: 403 });
    }

    return net.fetch(pathToFileURL(filePath).href);
  });
}

function openExternalUrl(url) {
  if (!url.startsWith("https://")) {
    return;
  }
  shell.openExternal(url).catch((error) => {
    console.error("Could not open external URL:", error);
  });
}

function installApplicationMenu() {
  const template = [
    {
      label: "File",
      submenu: [
        {
          label: "Reload",
          accelerator: "F5",
          click: () => mainWindow?.webContents.reload()
        },
        { type: "separator" },
        { role: "quit" }
      ]
    },
    {
      label: "Edit",
      submenu: [
        { role: "undo" },
        { role: "redo" },
        { type: "separator" },
        { role: "cut" },
        { role: "copy" },
        { role: "paste" },
        { role: "selectAll" }
      ]
    },
    {
      label: "View",
      submenu: [
        { role: "reload" },
        { role: "forceReload" },
        { role: "toggleDevTools" },
        { type: "separator" },
        { role: "resetZoom" },
        { role: "zoomIn" },
        { role: "zoomOut" },
        { role: "togglefullscreen" }
      ]
    },
    {
      label: "Help",
      submenu: [
        {
          label: "About DroneForge",
          click: () => {
            dialog.showMessageBox(mainWindow, {
              type: "info",
              title: "About DroneForge",
              message: "DroneForge",
              detail: `Version ${app.getVersion()}`
            });
          }
        }
      ]
    }
  ];
  Menu.setApplicationMenu(Menu.buildFromTemplate(template));
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1280,
    height: 850,
    minWidth: 800,
    minHeight: 600,
    show: false,
    backgroundColor: "#101a33",
    autoHideMenuBar: false,
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      sandbox: true
    }
  });

  mainWindow.once("ready-to-show", () => mainWindow.show());
  mainWindow.webContents.setWindowOpenHandler(({ url }) => {
    openExternalUrl(url);
    return { action: "deny" };
  });
  mainWindow.webContents.on("will-navigate", (event, url) => {
    const destination = new URL(url);
    if (destination.protocol === "app:"
        && destination.hostname === "droneforge") {
      return;
    }
    event.preventDefault();
    openExternalUrl(url);
  });
  mainWindow.on("closed", () => {
    mainWindow = null;
  });

  mainWindow.loadURL(APP_URL).catch((error) => {
    console.error("Could not load the DroneForge app:", error);
    dialog.showErrorBox(
      "DroneForge failed to start",
      "The application files could not be loaded. Reinstall the app and try again."
    );
    app.quit();
  });
}

app.whenReady().then(() => {
  registerAppProtocol();
  installApplicationMenu();
  createWindow();

  app.on("activate", () => {
    if (BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
}).catch((error) => {
  console.error("Electron startup failed:", error);
  app.quit();
});

app.on("window-all-closed", () => {
  if (process.platform !== "darwin") {
    app.quit();
  }
});
