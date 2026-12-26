# size-cli

Консольный конвертер байтов в двоичные единицы (KiB, MiB, GiB). Принимает одно неотрицательное целое число. При ошибке возвращает код 2.

```sh
go test ./...
go build -o size-cli .
./size-cli 1536
# 1.5 KiB
```

В разделе Actions у успешного запуска можно скачать архив `size-cli` с тремя сборками для amd64. На Linux и macOS после распаковки нужно выдать файлу право на запуск через `chmod +x`. При отправке тега `v*` сборки публикуются в Releases.

## Домашняя работа №2: Java-сервис в Docker

`java-service/` — HTTP-конвертер байтов на Java 21. Maven собирает исполняемый JAR в первом этапе Dockerfile; во второй этап попадает только JAR поверх Temurin JRE. Контейнер запускается без root.

### Скачать и запустить опубликованный образ

```sh
docker pull ghcr.io/shabbaame/size-service:v1.0.0
docker run --rm --name size-service -p 127.0.0.1:8080:8080 ghcr.io/shabbaame/size-service:v1.0.0
```

В другом терминале:

```sh
curl -fsS http://127.0.0.1:8080/health             # ok
curl -fsS 'http://127.0.0.1:8080/format?bytes=1536' # 1.5 KiB
```

### Собрать локально

Из корня репозитория выполните `docker build -t size-service:local ./java-service`. Запустите контейнер той же командой `docker run`, заменив тег GHCR на `size-service:local`.

### Как работает CI/CD

Джоба `java-image` в `.github/workflows/ci-cd.yml` запускается на пуше Git-тега вида `java-v*`. Например, из `java-v1.0.0` она убирает префикс `java-` и получает Docker-тег `v1.0.0`. Docker Buildx собирает и публикует образ для `linux/amd64` и `linux/arm64` одной операцией. Затем runner скачивает опубликованный образ, запускает контейнер и проверяет оба HTTP-эндпоинта. Для входа в GHCR используется выдаваемый GitHub Actions токен с правом `packages: write`; не нужно создавать отдельный секрет.
