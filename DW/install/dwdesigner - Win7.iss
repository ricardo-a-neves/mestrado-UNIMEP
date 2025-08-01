[Setup]
AppName=WAVE
AppVerName=WAVE 1.0
DefaultDirName={pf}\WAVE
DefaultGroupName=WAVE
Compression=lzma
SolidCompression=yes
OutputDir=outputWin7
PrivilegesRequired=none

[Files]
Source: "wave.bat"; DestDir: "C:\WAVE\bin"
Source: "deploy\dw.jar"; DestDir: "C:\WAVE\lib"
Source: "..\deploy\jars\*.jar"; DestDir: "C:\WAVE\lib"

Source: "dw.fdb"; DestDir: "C:\WAVE\database"; Flags: replacesameversion uninsneveruninstall

Source: "dw.properties"; DestDir: "C:\WAVE\dw"
Source: "firebird\*"; DestDir: "C:\WAVE\firebird"; Flags: recursesubdirs

[Icons]
Name: "{group}\WAVE"; Filename: "C:\WAVE\bin\wave.bat"; WorkingDir: "C:\WAVE\bin"

