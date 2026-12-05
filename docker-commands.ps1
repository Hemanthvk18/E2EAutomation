param(
# Select the Docker action:
# build     = Build or update the Docker image only.
# run       = Execute tests using the existing Docker image.
# build-run = Build the latest image and then execute tests.
    [ValidateSet("build", "run", "build-run")]
    [string]$Action = "run"
)

# Always execute commands from the project root directory.
Set-Location $PSScriptRoot

switch ($Action)
{

    # --------------------------------------------------
    # ACTION 1: BUILD
    # WHEN TO USE:
    # Use when you modify Java code, feature files,
    # step definitions, Runner.java, Dockerfile, etc.,
    # and want to build the image without running tests.
    # COMMAND: .\docker-commands.ps1 build
    # --------------------------------------------------
    "build" {
        Write-Host "Building Docker image..."
        docker build -t qa-automation:phase1 .

        if ($LASTEXITCODE -ne 0)
        {
            Write-Error "Docker image build failed!"
            exit 1
        }
    }

    # --------------------------------------------------
    # ACTION 2: RUN
    # WHEN TO USE:
    # Use when no source code changes have been made
    # and you want to execute tests using the existing image.
    # COMMAND: .\docker-commands.ps1 run
    # --------------------------------------------------
    "run" {
        Write-Host "Running Selenium automation tests..."

        if (-not (Test-Path ".env"))
        {
            Write-Error ".env file not found!"
            exit 1
        }

#        docker run --rm --shm-size=2g `
#            --env-file .env `
#            qa-automation:phase1

        docker run --rm --shm-size=2g `
            --env-file .env `
            --mount "type=bind,source=$((Get-Location).Path)\docker-reports\allure-results,target=/app/docker-reports/allure-results" `
            --mount "type=bind,source=$((Get-Location).Path)\docker-reports\allure-reports,target=/app/docker-reports/allure-reports" `
            --mount "type=bind,source=$((Get-Location).Path)\docker-reports\history,target=/app/docker-reports/history" `
            qa-automation:phase1 `
            "mvn" "clean" "test" `
            "-Dallure.results.directory=docker-reports/allure-results" `
            "-Dallure.report.directory=docker-reports/allure-reports" `
            "-Dallure.history.directory=docker-reports"

        if ($LASTEXITCODE -ne 0)
        {
            Write-Error "Docker test execution failed!"
            exit 1
        }
    }

    # --------------------------------------------------
    # ACTION 3: BUILD-RUN
    # WHEN TO USE:
    # Use when you have made code changes and want
    # to rebuild the image and execute tests immediately.
    # COMMAND: .\docker-commands.ps1 build-run
    # --------------------------------------------------
    "build-run" {
        Write-Host "Building latest Docker image..."

        docker build -t qa-automation:phase1 .

        if ($LASTEXITCODE -ne 0)
        {
            Write-Error "Docker image build failed!"
            exit 1
        }

        Write-Host "Starting test execution..."

#        docker run --rm --shm-size=2g `
#            --env-file .env `
#            qa-automation:phase1


        docker run --rm --shm-size=2g `
            --env-file .env `
            --mount "type=bind,source=$((Get-Location).Path)\docker-reports\allure-results,target=/app/docker-reports/allure-results" `
            --mount "type=bind,source=$((Get-Location).Path)\docker-reports\allure-reports,target=/app/docker-reports/allure-reports" `
            --mount "type=bind,source=$((Get-Location).Path)\docker-reports\history,target=/app/docker-reports/history" `
            qa-automation:phase1 `
            "mvn" "clean" "test" `
            "-Dallure.results.directory=docker-reports/allure-results" `
            "-Dallure.report.directory=docker-reports/allure-reports" `
            "-Dallure.history.directory=docker-reports"


        if ($LASTEXITCODE -ne 0)
        {
            Write-Error "Docker test execution failed!"
            exit 1
        }
    }
}
