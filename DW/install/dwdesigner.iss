[Setup]
AppName=WAVE
AppVerName=WAVE 1.0
DefaultDirName={pf}\WAVE
DefaultGroupName=WAVE
Compression=lzma
SolidCompression=yes
OutputDir=output
PrivilegesRequired=none

[Files]
Source: "wave.bat"; DestDir: "{app}\bin"
Source: "deploy\dw.jar"; DestDir: "{app}\lib"
Source: "..\deploy\jars\*.jar"; DestDir: "{app}\lib"

Source: "dw.fdb"; DestDir: "{app}\database"; Flags: replacesameversion uninsneveruninstall

Source: "dw.properties"; DestDir: "{app}\dw"
Source: "firebird\*"; DestDir: "{app}\firebird"; Flags: recursesubdirs

[Icons]
Name: "{group}\WAVE"; Filename: "{app}\bin\wave.bat"; WorkingDir: "{app}\bin"

