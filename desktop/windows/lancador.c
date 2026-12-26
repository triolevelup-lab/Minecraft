/* Sementerra.exe: abre o jogo com o Java que vem junto, dentro do proprio processo.
   Assim a barra de tarefas, o firewall e o driver de video enxergam "Sementerra", e nao "Java". */
#include <windows.h>
#include <stdio.h>
#include <wchar.h>

/* notebooks com duas placas de video: pede a mais forte */
__declspec(dllexport) DWORD NvOptimusEnablement = 1;
__declspec(dllexport) int AmdPowerXpressRequestHighPerformance = 1;

/* o pedacinho do jni.h que interessa */
typedef int jint; typedef unsigned char jboolean; typedef void* jobject;
typedef struct { char* optionString; void* extraInfo; } JavaVMOption;
typedef struct { jint version; jint nOptions; JavaVMOption* options; jboolean ignoreUnrecognized; } JavaVMInitArgs;
typedef jint (__stdcall *CriaVM)(void** vm, void** env, void* args);
typedef void** Env;

static wchar_t dir[32768];
static void erro(const wchar_t* t) { MessageBoxW(NULL, t, L"Sementerra", MB_ICONERROR | MB_OK); }

int WINAPI wWinMain(HINSTANCE h, HINSTANCE ant, PWSTR linha, int mostra) {
    (void) h; (void) ant; (void) linha; (void) mostra; static wchar_t c[32768];
    DWORD n = GetModuleFileNameW(NULL, dir, 32000); while (n > 0 && dir[n - 1] != L'\\') n--; dir[n > 0 ? n - 1 : 0] = 0; SetCurrentDirectoryW(dir);
    swprintf(c, 32768, L"%ls\\Sementerra.jar", dir); if (GetFileAttributesW(c) == INVALID_FILE_ATTRIBUTES) { erro(L"N\u00e3o achei os arquivos do jogo.\n\nSe voc\u00ea baixou o ZIP, extraia a pasta inteira antes de abrir o Sementerra."); return 1; }
    swprintf(c, 32768, L"%ls\\java\\bin", dir); SetDllDirectoryW(c); wcscat(c, L"\\server\\jvm.dll"); HMODULE j = LoadLibraryExW(c, NULL, LOAD_WITH_ALTERED_SEARCH_PATH);
    if (!j) { erro(L"N\u00e3o consegui abrir o Java que vem com o jogo.\n\nExtraia a pasta inteira do ZIP (ou instale de novo) e tente outra vez."); return 1; }
    CriaVM cria = (CriaVM) (void*) GetProcAddress(j, "JNI_CreateJavaVM"); if (!cria) { erro(L"O Java que vem com o jogo est\u00e1 incompleto."); return 1; }
    MEMORYSTATUSEX m; m.dwLength = sizeof m; GlobalMemoryStatusEx(&m); long mb = (long) (m.ullTotalPhys / 1048576 / 2); if (mb < 768) mb = 768; if (mb > 3072) mb = 3072;
    char mem[40]; void *vm = NULL, *ev = NULL; int r = -1;
    for (int t = 0; t < 3 && r != 0; t++) { /* se faltar memoria, tenta com menos */
        sprintf(mem, "-Xmx%ldm", mb); JavaVMOption o[] = {{"-Djava.class.path=Sementerra.jar", 0}, {mem, 0}, {"-Xms128m", 0}, {"-XX:+UseG1GC", 0}, {"-XX:MaxGCPauseMillis=12", 0}, {"-Dfile.encoding=UTF-8", 0}, {"--enable-native-access=ALL-UNNAMED", 0}};
        JavaVMInitArgs a = {0x00010008, sizeof o / sizeof o[0], o, 1}; r = cria(&vm, &ev, &a); mb = mb * 6 / 10;
    }
    if (r != 0) { erro(L"O Java n\u00e3o conseguiu come\u00e7ar.\n\nFeche outros programas para liberar mem\u00f3ria e tente de novo."); return 1; }
    /* posicoes da tabela JNI: 6 FindClass, 113 GetStaticMethodID, 141 CallStaticVoidMethod, 172 NewObjectArray, 15 ExceptionOccurred, 16 ExceptionDescribe */
    void** f = *(void***) ev; jobject (*acha)(void*, const char*) = (void*) f[6]; void* (*metodo)(void*, jobject, const char*, const char*) = (void*) f[113]; void (*chama)(void*, jobject, void*, ...) = (void*) f[141]; jobject (*vetor)(void*, jint, jobject, jobject) = (void*) f[172]; jobject (*falhou)(void*) = (void*) f[15];
    jobject k = acha(ev, "com/triolevelup/sementerra/desktop/DesktopLauncher"), s = acha(ev, "java/lang/String"); void* g = k ? metodo(ev, k, "main", "([Ljava/lang/String;)V") : NULL;
    if (!g) { erro(L"Os arquivos do jogo est\u00e3o incompletos. Baixe ou instale de novo."); return 1; }
    chama(ev, k, g, vetor(ev, 0, s, NULL)); if (falhou(ev)) { erro(L"O Sementerra parou com um erro."); return 1; } return 0;
}
