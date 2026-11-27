# Docker Compose -- Quick Reference for the QA Automation Framework

This guide covers the Docker Compose commands used by the Selenium Java
automation framework.

Run these commands in **PowerShell**, from the project root folder (the
folder containing `docker-compose.yml`).

## Current setup

-   Compose service: `qa-automation`
-   Container name: `qa-automation-compose`
-   Image: `qa-automation:phase1`
-   Test command: `mvn clean test`
-   Credentials: loaded from `.env`
-   Allure results, reports, and history: persisted through bind-mounted
    folders under `docker-reports/`
-   Shared memory: 2 GB (`shm_size: "2gb"`)

> Keep `.env` out of Git. Do not put real passwords or tokens in this
> document or commit them to the repository.

------------------------------------------------------------------------

## 1. Start the automation and display logs in the console

``` powershell
docker compose up
```

**When to use:** Use this when you want to start the Compose service and
watch its output directly in the current terminal.

**What happens:** - Docker creates the container if it does not exist,
or starts/recreates it as needed. - Maven runs the command configured in
`docker-compose.yml`. - Test logs appear directly in the terminal. -
When the Maven process finishes, the container exits.

**Expected result:** Maven should finish with `BUILD SUCCESS` if the
tests pass. Check the test summary for failures and errors.

## 2. Start the automation in the background

``` powershell
docker compose up -d
```

**When to use:** Use detached mode when you want the container to run in
the background instead of occupying the terminal with logs.

**What happens:** Docker starts the Compose service and returns control
to PowerShell. It does not mean the tests have finished.

**Expected result:** The container should initially show as running
(`Up`) while Maven is executing. It will show as exited after the test
process completes.

## 3. Check the current container status

``` powershell
docker compose ps
```

**When to use:** Use this to check the status of the Compose services,
especially while tests are running.

**What happens:** Displays the Compose services and their current state.

**Typical status:** - `Up` -- the container is running. - No running
service shown -- the service may have completed or stopped.

## 4. Check all containers, including stopped/exited ones

``` powershell
docker compose ps -a
```

**When to use:** Use this after test execution to confirm whether the
container completed.

**What happens:** Displays containers including stopped or exited
containers.

**Typical result:** - `Exited (0)` -- the container process completed
successfully. - A non-zero exit code -- the process ended with an error;
inspect the logs.

> `Exited (0)` confirms the container process returned success. Also
> check the Maven test summary to confirm the number of passed and
> failed tests.

## 5. View the container logs

``` powershell
docker compose logs
```

**When to use:** Use this to view the available logs after execution or
when investigating a problem.

**What happens:** Prints the logs collected for the Compose service.

## 6. Follow logs while the tests are running

``` powershell
docker compose logs -f
```

**When to use:** Use this after starting in detached mode
(`docker compose up -d`) when you want to watch Maven and test output
live.

**What happens:** Streams new log lines as they are produced.

**Important:** Press `Ctrl + C` to stop following the logs. This only
exits log-follow mode; it does **not** stop the container.

## 7. Stop a running Compose service

``` powershell
docker compose stop
```

**When to use:** Use this when you need to stop a currently running
service without removing its container.

**What happens:** Stops the running container. The container remains
available to be started again.

## 8. Start an existing stopped container

``` powershell
docker compose start
```

**When to use:** Use this to start an existing stopped Compose container
without recreating it.

**What happens:** Starts the existing container using its existing
configuration. If its configured command is a test command, that command
runs again.

> If you have changed `docker-compose.yml` or need Compose to recreate
> the container to apply configuration changes, use `docker compose up`
> instead.

## 9. Stop and remove the Compose container and network

``` powershell
docker compose down
```

**When to use:** Use this when you have finished working with the
Compose environment and want to remove its containers and
Compose-created network.

**What happens:** - Stops the Compose services if they are running. -
Removes the Compose containers. - Removes the Compose-created network.

**What it does not normally remove:** - Your Docker image
(`qa-automation:phase1`). - Your host project files. - Your bind-mounted
report folders under `docker-reports/`. - Your `.env` file.

Do not add `-v` unless you intentionally want to remove Compose-managed
named volumes. Your current report folders are bind mounts, so `down`
does not delete those host folders.

## 10. Rebuild the image manually

``` powershell
docker build -t qa-automation:phase1 .
```

**When to use:** Use this after changing Java source code, dependencies,
the Dockerfile, or other files copied into the image.

**What happens:** Builds a new version of the image using the current
Dockerfile and tags it as `qa-automation:phase1`.

**Important:** Your current Compose file specifies
`image: qa-automation:phase1` and does not contain a `build:` section.
Therefore, `docker compose up` alone does not rebuild the image. Build
it manually before starting Compose when the image contents need
updating.

------------------------------------------------------------------------

## Recommended daily workflow

### Run tests and watch logs directly

``` powershell
docker compose up
```

### Or run in the background and follow the logs

``` powershell
docker compose up -d
docker compose ps
docker compose logs -f
docker compose ps -a
```

### After changing source code or the Dockerfile

``` powershell
docker build -t qa-automation:phase1 .
docker compose up
```

### When you want to clean up the Compose container

``` powershell
docker compose down
```

------------------------------------------------------------------------

## Quick understanding

  ------------------------------------------------------------------------------
Command                                    Main purpose
  ------------------------------------------ -----------------------------------
`docker compose up`                        Start and watch execution

`docker compose up -d`                     Start in background

`docker compose ps`                        Check current service status

`docker compose ps -a`                     Include exited containers

`docker compose logs`                      Display logs

`docker compose logs -f`                   Follow logs live

`docker compose stop`                      Stop without removing

`docker compose start`                     Start an existing stopped container

`docker compose down`                      Remove Compose containers and
network

`docker build -t qa-automation:phase1 .`   Rebuild the automation image
------------------------------------------------------------------------------

## Troubleshooting pointers

-   If the container exits with a non-zero code, inspect
    `docker compose logs` and the Maven error.
-   If the image is outdated after source or Dockerfile changes, rebuild
    it with `docker build -t qa-automation:phase1 .`.
-   If credentials are missing, check that `.env` exists in the project
    root and contains the expected variable names. Never print or share
    the secret values.
-   If Allure reports are not updated, check the Maven logs and verify
    that the host-side `docker-reports/` folders are mounted as
    configured.
