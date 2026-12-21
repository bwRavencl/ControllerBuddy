FROM mcr.microsoft.com/devcontainers/java:25-trixie@sha256:c422a8ff26dfdc23d05cabe5ffd8bb076f34efd4bb08ce71a4db17bd69f21f17

RUN apt-get update && apt-get install -y --no-install-recommends \
    fonts-noto-core \
    libgtk-3-0 \
    && rm -rf /var/lib/apt/lists/*
