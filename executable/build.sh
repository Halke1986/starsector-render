x86_64-w64-mingw32-windres fr.rc -O coff -o fr-icon.o
x86_64-w64-mingw32-gcc -Wall -Wextra -O2 -municode -mwindows -s \
    fr.c fr-icon.o -o fr.exe -luser32