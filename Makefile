SHELL := /bin/bash
.DEFAULT_GOAL := help
ANDROID_HOME ?= $(HOME)/Android/Sdk
export ANDROID_HOME
export PATH := $(ANDROID_HOME)/cmdline-tools/latest/bin:$(ANDROID_HOME)/platform-tools:$(ANDROID_HOME)/emulator:$(PATH)
AVD ?= SoAgenda35
ABI ?= x86_64
IMAGE := system-images;android-35;google_apis;$(ABI)
PORT ?= 5554
SERIAL ?= emulator-$(PORT)
ADB = adb -s $(SERIAL)
DEBUG_KEY := $(CURDIR)/.build/debug.p12

.PHONY: help deps emulator-deps test build bundle release emulator install run verify
help:
	@echo 'make deps | test | build | bundle | emulator-deps | emulator | install | run | release | verify'

deps:
	sdkmanager --sdk_root="$(ANDROID_HOME)" platform-tools 'platforms;android-36' 'build-tools;35.0.0'

emulator-deps: deps
	sdkmanager --sdk_root="$(ANDROID_HOME)" emulator "$(IMAGE)"
	@avdmanager list avd -c | grep -Fxq "$(AVD)" || echo no | avdmanager create avd -n "$(AVD)" -k "$(IMAGE)"

test:
	mkdir -p .build/tests
	javac -encoding UTF-8 -d .build/tests tests/android/telecom/*.java Filtro.java Estado.java tests/Test.java tests/EstadoTest.java
	java -ea -cp .build/tests Test
	java -ea -cp .build/tests br.app.soagenda.EstadoTest

$(DEBUG_KEY):
	mkdir -p .build
	keytool -genkeypair -keystore "$@" -alias debug -storepass android -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Debug

bundle: export BUNDLE=1
bundle: export KEY_ALIAS=debug
bundle: build

build: $(DEBUG_KEY)
	KEYSTORE="$(DEBUG_KEY)" STOREPASS=android bash build.sh

release: test
	@test -n "$$KEYSTORE" && test -n "$$STOREPASS" || { echo 'Defina KEYSTORE e STOREPASS'; exit 1; }
	BUNDLE=1 bash build.sh

verify:
	"$(ANDROID_HOME)/build-tools/35.0.0/apksigner" verify --print-certs SoAgenda.apk

emulator:
	emulator -avd "$(AVD)" -port "$(PORT)" -no-snapshot-load

install: build
	$(ADB) install -r SoAgenda.apk

run: install
	$(ADB) shell am start -W -n br.app.soagenda/.Inicio
