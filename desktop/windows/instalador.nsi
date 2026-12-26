; Instalador do Sementerra: um arquivo só, em português, sem pedir senha de administrador
Unicode true
Target amd64-unicode
!include "MUI2.nsh"
Name "Sementerra"
OutFile "${SAIDA}"
InstallDir "$LOCALAPPDATA\Programs\Sementerra"
InstallDirRegKey HKCU "Software\Sementerra" "Pasta"
RequestExecutionLevel user
SetCompressor /SOLID lzma
BrandingText "Sementerra ${VERSAO}"
VIProductVersion "${VERSAO}.0"
VIAddVersionKey /LANG=1046 "ProductName" "Sementerra"
VIAddVersionKey /LANG=1046 "FileDescription" "Instalador do Sementerra"
VIAddVersionKey /LANG=1046 "FileVersion" "${VERSAO}"
VIAddVersionKey /LANG=1046 "ProductVersion" "${VERSAO}"
VIAddVersionKey /LANG=1046 "LegalCopyright" "Triolevelup"
!define MUI_ICON "../src/main/resources/icone/sementerra.ico"
!define MUI_UNICON "../src/main/resources/icone/sementerra.ico"
!define MUI_ABORTWARNING
!define MUI_WELCOMEPAGE_TITLE "Bem-vindo ao Sementerra!"
!define MUI_WELCOMEPAGE_TEXT "Um mundo de blocos que nasce de uma semente: sete dimensões, máquinas, veículos, chefes e criaturas que só existem no seu mundo.$\r$\n$\r$\nClique em Avançar para instalar. Não precisa de senha de administrador nem de Java."
!define MUI_FINISHPAGE_RUN "$INSTDIR\Sementerra.exe"
!define MUI_FINISHPAGE_RUN_TEXT "Jogar agora"
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "PortugueseBR"
!define DESINSTALA "Software\Microsoft\Windows\CurrentVersion\Uninstall\Sementerra"
Section
  SetOutPath "$INSTDIR"
  RMDir /r "$INSTDIR\java"
  File /r "${PASTA}/*.*"
  WriteUninstaller "$INSTDIR\Desinstalar.exe"
  CreateShortcut "$DESKTOP\Sementerra.lnk" "$INSTDIR\Sementerra.exe"
  CreateShortcut "$SMPROGRAMS\Sementerra.lnk" "$INSTDIR\Sementerra.exe"
  WriteRegStr HKCU "Software\Sementerra" "Pasta" "$INSTDIR"
  WriteRegStr HKCU "${DESINSTALA}" "DisplayName" "Sementerra"
  WriteRegStr HKCU "${DESINSTALA}" "DisplayVersion" "${VERSAO}"
  WriteRegStr HKCU "${DESINSTALA}" "Publisher" "Triolevelup"
  WriteRegStr HKCU "${DESINSTALA}" "DisplayIcon" "$INSTDIR\Sementerra.exe"
  WriteRegStr HKCU "${DESINSTALA}" "UninstallString" '"$INSTDIR\Desinstalar.exe"'
  WriteRegDWORD HKCU "${DESINSTALA}" "NoModify" 1
  WriteRegDWORD HKCU "${DESINSTALA}" "NoRepair" 1
SectionEnd
Section "Uninstall"
  ; os mundos ficam em %APPDATA%\Sementerra e não são apagados
  RMDir /r "$INSTDIR\java"
  Delete "$INSTDIR\Sementerra.exe"
  Delete "$INSTDIR\Sementerra.jar"
  Delete "$INSTDIR\LEIA-ME.txt"
  Delete "$INSTDIR\Desinstalar.exe"
  RMDir "$INSTDIR"
  Delete "$DESKTOP\Sementerra.lnk"
  Delete "$SMPROGRAMS\Sementerra.lnk"
  DeleteRegKey HKCU "${DESINSTALA}"
  DeleteRegKey HKCU "Software\Sementerra"
SectionEnd
