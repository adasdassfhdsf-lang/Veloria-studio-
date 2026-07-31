name: VeloriaStudio Jar Derle

on:
  push:
    branches: [ "main", "master" ]
  workflow_dispatch: {}

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: JDK 21 Kur
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '21'
          cache: 'maven'

      - name: Maven ile Derle
        run: mvn -B clean package

      - name: Jar Dosyasını Yükle (Artifact)
        uses: actions/upload-artifact@v4
        with:
          name: VeloriaStudio-jar
          path: target/VeloriaStudio.jar
