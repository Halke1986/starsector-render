#include <windows.h>
#include <stdio.h>
#include <wchar.h>

static int report_error(const wchar_t *operation, DWORD error)
{
    wchar_t detail[512] = L"";
    wchar_t message[768];
    FormatMessageW(FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS,
                   NULL, error, 0, detail, 512, NULL);
    swprintf(message, 768, L"%ls (Windows error %lu)\n%ls",
             operation, (unsigned long)error, detail);
    MessageBoxW(NULL, message, L"Fast Rendering", MB_OK | MB_ICONERROR);
    return 1;
}

int WINAPI wWinMain(HINSTANCE instance, HINSTANCE previous, PWSTR arguments, int show)
{
    static wchar_t directory[32768];
    static wchar_t java[32768];
    const wchar_t suffix[] = L"\\..\\jre\\bin\\javaw.exe";
    wchar_t command[] = L"javaw.exe @fr.vmparams";
    STARTUPINFOW startup = {0};
    PROCESS_INFORMATION process = {0};
    DWORD length, exit_code, error = ERROR_SUCCESS;
    wchar_t *separator;
    (void)instance;
    (void)previous;
    (void)arguments;
    (void)show;

    length = GetModuleFileNameW(NULL, directory, 32768);
    if (!length)
        return report_error(L"Could not locate fr.exe", GetLastError());
    if (length >= 32768)
        return report_error(L"Launcher path too long", ERROR_FILENAME_EXCED_RANGE);
    separator = wcsrchr(directory, L'\\');
    if (!separator)
        return report_error(L"Invalid launcher path", ERROR_BAD_PATHNAME);
    *separator = L'\0';
    if (wcslen(directory) + sizeof(suffix) / sizeof(*suffix) > 32768)
        return report_error(L"Java path too long", ERROR_FILENAME_EXCED_RANGE);
    wcscpy(java, directory);
    wcscat(java, suffix);

    startup.cb = sizeof(startup);
    if (!CreateProcessW(java, command, NULL, NULL, FALSE, 0, NULL,
                        directory, &startup, &process))
        return report_error(L"Could not start ..\\jre\\bin\\javaw.exe", GetLastError());

    CloseHandle(process.hThread);
    if (WaitForSingleObject(process.hProcess, INFINITE) == WAIT_FAILED ||
        !GetExitCodeProcess(process.hProcess, &exit_code))
        error = GetLastError();
    CloseHandle(process.hProcess);
    if (error)
        return report_error(L"Could not obtain Java exit status", error);
    return (int)exit_code;
}
