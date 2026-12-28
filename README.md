# Calcula Corrida

Aplicativo Android para exibir estimativas de valor por quilômetro e por hora a partir dos textos reconhecidos na tela.

## Baixar no celular

1. Abra a aba Actions deste repositório e selecione a execução mais recente de Gerar APK.
2. Na seção Artifacts, baixe CalculaCorrida-APK e extraia o ZIP.
3. Abra app-debug.apk no Android e siga as instruções de instalação exibidas pelo aparelho.
4. Abra Calcula Corrida e use o botão para acessar as configurações de acessibilidade. Ative o serviço somente se concordar com seu funcionamento.

O serviço usa capturas periódicas da tela e reconhecimento de texto no aparelho para calcular os valores. A leitura depende do formato exibido pelo aplicativo de corridas. A versão requer Android 11 ou superior.

## Compilar localmente

Com JDK 17, Android SDK 34 e Gradle 8.7 instalados, entre na pasta CalculaCorrida e execute `gradle assembleDebug`. O APK será gerado em app/build/outputs/apk/debug/.
