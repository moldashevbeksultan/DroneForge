const { spawn } = require("node:child_process");

const electronPath = require("electron");
const childEnvironment = { ...process.env };
delete childEnvironment.ELECTRON_RUN_AS_NODE;

const electronProcess = spawn(
  electronPath,
  [__dirname, ...process.argv.slice(2)],
  {
    env: childEnvironment,
    stdio: "inherit",
    windowsHide: false
  }
);

electronProcess.on("error", (error) => {
  console.error("Could not start Electron:", error);
  process.exitCode = 1;
});

electronProcess.on("exit", (code, signal) => {
  if (signal) {
    console.error(`Electron exited after signal ${signal}.`);
    process.exitCode = 1;
    return;
  }
  process.exitCode = code ?? 1;
});
