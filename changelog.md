v1.0.10

- Replaced fr.exe with a different implementation. Perhaps the new version will not trigger false positive antivirus warnings.  
- Fixed visual artifacts in rendered text that could occur when using BoxUtil 1.5.x. Reported by kadra,  I AIN'T SHIT. and Oddish.

v1.0.9

- Temporarily removed the fr.exe file. The file will be restored once antivirus warning issue is resolved.

v1.0.8

- Fixed an issue that could lead to game slowdown without FPS drop when using Vsync. Reported by Singpizza.
- Added support for glTexEnvf and glGetTexEnvf, required by Catch.Release. Reported by Histidine.
- Builtin profiler now gathers simulation update duration.

v1.0.7

- Added compatibility with Halo Industries. Incompatibility reported by Nightfall Gemini.
- Added support for OpenGL ARBFramebufferObject and EXTFramebufferObject extensions, required by Indevo and Graphicslib.
- Minor performance and stability improvements.

v1.0.6

- Fixed an issue that could lead to excessive native memory allocation when rendering particles. Reported by Newbosauras.
- Fixed an issue that could cause textured entities to render as solid colors. Reported by multiple users.

v1.0.5

- Added compatibility with Starsector Marines. Incompatibility reported by Dokuro.
- Updated the Fast Rendering Java agent to address a startup crash with 远行星号 0.98a-RC8 中文汉化版（优化测试版）. Issue reported by f25h-233.

v1.0.4rc2

- Fixed an issue where some stars were not being rendered. Reported by Voidwitch, Raccoon AltCat and kadra,  I AIN'T SHIT.
- Fixed a number of issues related to text rendering. Reported by kadra,  I AIN'T SHIT.
    
v1.0.4rc1

- Optimized planet rendering performance.
- Added fr.exe launcher.

v1.0.3

- Added compatibility with Weapon Tooltip Preview. Incompatibility reported by wing.
- Fixed an assertion error that could occur when a mod issued an incorrect shader query. Reported by alice.

v1.0.2

- Fixed and re-enabled improved frame synchronization. Animation should be smooth again, with stable frame rates.
- Fixed texture edge artifacts, such as the bottom row of pixels appearing at the top of a portrait.

v1.0.2rc1

- Fixed an issue that caused some text to appear washed out. Reported by Slubernoob.
- Added logs for debugging certain rare crashes.
- Fixed an assertion error that could occur when entering BoxUtil test mission. Reported by alice.

v1.0.1

- Fixed particle flickering during combat with Shrouded Dweller. Reported by Pyroball.
- Temporarily disabled improved frame synchronization after it caused slowdowns in Starsector 0.98.5a. Reported by Slubernoob and Le Lemming.

v1.0.1rc1

- Fixed a number of crashes when using Shadowverse/szb combat wheel menu. Reported by 下北泽远野.
- Fixed an asynchronous pipeline stall crash when using Red Stripe DisintegratorBean (no typo). Reported by cxw920.
- Optimized game startup time.
- fr.bat terminal stays opened if the game crashes. Suggested by wing.

v1.0.0

- Fixed an issue where some textures were not rendering when using BoxUtils and VRAM Optimizer. Reported by Hexxed.
- Fixed FR watermark rendering. Reported by wing.

v1.0.0rc1

- Added compatibility with Starsector 0.98.5a. Many thanks to wing for testing Mac and Linux releases.
- Removed the separate fr.agent.jar. Suggested by wing.
- Performance and stability improvements.

v0.9.8

- Promoted v0.9.8rc1 to stable. No changes.

v0.9.8rc1

- Added support for glColorPointer(int, int, int, ByteBuffer). Suggested by foiler.
- Added support for glProgramParameteri, required by BoxUtil 1.6.x. Reported by 下北泽远野.
- Optimized Rules loading. Suggested by yeah_im_fish.
- Optimized game startup time.
- Added logging during the initial phase of game loading.

v0.9.7

- Fixed a freeze during game loading which could occur when using frame limiters, such as NVIDIA Background Application Max Frame Rate. Reported by IamNooBZaii.
- Added support for VRAM Optimizer 1.0.46.

v0.9.7rc2

- Removed support for VRAM Optimizer 1.0.37 and earlier.
- Optimized game startup time.
- Fixed an issue where the screen could remain black after Alt+Tabbing back into the game during loading.
- Improved logging in case of assertion errors.

v0.9.7rc1

- The game window now remains responsive during loading. It is possible to Alt+Tab in and out or close the window at any time.

v0.9.6
 
- Fixed an issue where portraits in Combat Chatter message boxes were not rendering.
- Added fr.version.txt file and fr.version system property. Suggested by Lukas04 and Numan.

v0.9.6rc4

- Fixed visual artifacts visible when using Combat Chatter. Reported by lChronosl and MiniRockytheOracle.

v0.9.6rc3

- Optimized font rendering performance.

v0.9.6rc2

- Fixed a NoClassDefFoundError during game startup when using Shadowverse/szb. Reported by IamNooBZaii.

v0.9.6rc1

- Removed Starsector's use of OpenGL display lists to simplify the OpenGL simulation layer.

v0.9.5

- Added support for glBindAttribLocation and glBindFragDataLocation, required by BoxUtil 1.6.x. Suggested by wzmsykk.

v0.9.4

- Fixed an issue where reading a file from a specified directory could return the contents of a file with the same name from a different directory. Reported by Numan.
- Added a workaround for incorrect LazyFont rendering when using VRAM Optimizer. The underlying issue remains unresolved. Reported by Klark Morrigan.
- Fixed an issue where italic text was misaligned. Reported by kanameme.
- Added support for glBindTextures and glMultiDrawArrays, required by BoxUtil 1.6.x. BoxUtil 1.6.x is still not fully supported.

v0.9.3

- Fixed a regression in CMUtils compatibility.

v0.9.2

- Fixed excessive memory copying during particle rendering that reduced frame rates. Reported by foiler.
- Optimized Sprite region rendering. Suggested by foiler.

v0.9.2rc2

- Fixed a NullPointerException when accessing particle list. Reported by wing and MidnightLight.
- Improved particle list handling, which should prevent desynchronization between mods and game engine.
- Fixed engine contrail particles rendering below planets. Suggested by foiler.

v0.9.2rc1

- Optimized particle rendering.

v0.9.1

- Promoted v0.9.1rc1 to stable. No changes.

v0.9.1rc1

- Optimized rendering performance.
- Added a debug tool for diagnosing game freezes.
- Added support for glGetFloat(GL_MODELVIEW_MATRIX, modelview). Required by Political Map mod.

v0.9.0

- Port improved frame synchronization from v0.8.10. This should reintroduce smooth animation.
- Removed busy wait from frame synchronization. This should reduce CPU usage.
- Added oats for DeCell, so he can reach the desired girth. Suggested by DeCell.

v0.9.0rc2

- Fixed a race condition during sound loading at game startup. Reported by wing.
- Added support for Unix paths with a slash prefix. Issue reported by wing.
- Added support for Starsector Marines. Incompatibility reported in The Bar.

v0.9.0rc1

- Added a number of bugs and regressions. No expected improvement for the user. 

v0.8.10

- Promoted v0.8.10rc3 to stable. No changes.

v0.8.10rc3

- Fixed an asynchronous pipeline stall crash when using FarsightDrive. Reported by Hierophant.Slayer.
- Fixed a bug in OpenGL array buffer handling that could cause a crash when using CMUtils. Reported by cake.
- Added support for windowLocationX/Y is Starsector settings.json. Issue reported by Bass.

v0.8.10rc2

- Fixed a NullPointerException when loading textures. Reported by Coffee Cat.
- Fixed an assertion error that could occur when querying OpenGL shader parameters. Reported by cake.

v0.8.10rc1

- Added handling for file paths ending with a whitespace, as introduced by Persean Separatist 0.9.0. Issue reported by lChronosl.
- Enabled mipmap generation for all textures.
- Fixed Vulpoids dynamic portraits not rendering correctly when using VRAM Optimizer. Reported by Rrewin.
- Improved lazy texture logic to ensure no conflict between uploads. 

v0.8.9

- Improved exception handling during game startup.
- Added support for official, non-bootlegged CMUtils.
- Added a workaround for AMD driver crash when reading compressed textures.
- Fixed an asynchronous pipeline stall crash when using BoxUtil. Reported by SSLNDYL.

v0.8.8

- Fixed an assertion error that could occur when unbinding OpenGL textures. Reported by Breamic and br857g.
- Added support for VRAM Optimizer 1.0.38. Texture lazy upload lag is now substantially reduced.
- Improved logging and profiling of lazy texture upload.

v0.8.7

- Added glGetTexParameteri method. Suggested by DeCell.
- Fixed glOrtho method implementation. Reported by Kirill.
- Fixed visual error when rendering campaign radar.

v0.8.7rc1

- Reduced the number of file handles open concurrently during game startup. Issue reported by FERNANDO.
- Fixed a number of assertion errors.

v0.8.6

- Fixed a number of assertion errors by implementing missing rendering engine features.
- Fixed another instance of a crash when calling glDeleteTextures with a negative parameter. Reported by Zygorg.

v0.8.5

- Reduced lazy texture loading lag.
- Fixed a bug that occasionally prevented saved games from being loaded.
- Improved file path handling on Linux and Mac. Implemented in cooperation with wing.
- Fixed a crash when calling glDeleteTextures with a negative parameter.
- Added compatibility for Catch.Release. Incompatibility reported by SirHartley.

v0.8.5rc2

- Fixed a crash when VramOptimizer/jars/GameFunctions.jar file was not found.

v0.8.5rc1

- Optimized game startup time.
- Added several stability improvements to the rendering engine.
- Implemented lazy texture loading. DDS textures will now load when required, instead of during game startup. This greatly reduces VRAM usage at the cost of possible stuttering when loading large batches of textures at once. 

v0.8.4

- Fixed a regression where it was impossible to start a new game with Nexerelin. Reported by Forgotten.
- Added support for Shadowverse/szb. Incompatibility reported by leo2334abc.
- Added handling for file paths ending with a dot, as introduced by the Reborn as a Space Mercenary mod. Issue reported by Raven.
- Fixed a regression in glGetTexImage method.

v0.8.4rc1

- Improved rendering stability and performance when using BoxUtil.
- Fixed missing entities and image flicker that could occur on certain low-end GPUs when using BoxUtil. 

v0.8.3
 
- Fixed a NullPointerException when loading PMMM with PMMMVE. Reported by AlfadorZero, hyperspace turtle.
- Implemented a workaround for an AMD driver crash when using VRAM Optimizer, GraphicsLib, and Moci Ship Pack together. Reported by MidnightLight and lChronosl.
- Optimized game startup time.

v0.8.2

- Added support for VRAM Optimizer. When installed, Fast Rendering uses its DDS texture cache, reducing game load times and eliminating the initial VRAM usage spike.
- Fixed a NullPointerException when loading Valhalla Starworks. Reported by Hyperkayak.

v0.8.1

- Minor rendering performance optimizations.
- Added `fr.noterminal.bat`, which starts the game faster. A terminal window still appears during startup, but it can be closed safely.
- Optimized game startup time.

v0.8.0

- Ported the bytecode modification pipeline from a custom system class loader to a Java agent.

v0.7.7

- Fixed a regression causing increased VRAM usage. Reported by MidnightLight.

v0.7.6

- Optimized game startup time.
- Added support for VRAM Optimizer.

v0.7.5

- Fixed an asynchronous pipeline stall crash when calling glIsEnabled(GL_SCISSOR_TEST). Reported by mamick.
- Fixed entity flicker after game load.
- Improved combat rendering performance by caching tesselation results.

v0.7.4

- Fixed an asynchronous pipeline stall crash when using Red Stripe Knight. Reported by FM-Boy, White Steel and TTagaï.

v0.7.3

- Fixed visual errors when rendering damage decals. Reported by wing.
- Added support for PatchLib. Incompatibility reported by Lukas04.

v0.7.2

- Fixed rendering regressions that caused performance degradation when using BoxUtil. Reported by multiple users.
- Fixed rendering regressions that caused visual errors when using GL15 methods.
- Improved rendering performance.

v0.7.1b

- Fixed an Asynchronous pipeline stall that could crash the game when using Console Commands. Reported by WonkerBonker.
- Improved rendering performance.
- Reduced VRAM usage.
- Added additional metrics to the performance profile.
- Fixed a hotkey conflict that caused asset reloads when toggling the performance profile while Starsector devMode was enabled.
- Fixed a crash when performing devMode asset reload.

v0.7.0

- Resolved rendering-related frame rate drops affecting multiple users.
- Profiling events are no longer emitted unless a performance profile is being gathered.
- Changed profiler shortcut to CTRL + SHIFT + F8.
- Added support for javaagent. Suggested by President Matt Damon.

v0.6.8

- Added support for BoxUtil 1.5.4.

v0.6.7

- Fixed rendering regressions that caused visual artifacts. Reported by lchronosl.
- Improved exception logging in the multithreaded rendering engine.

v0.6.6

- Reverted JVM Xss parameter to 4mb, improving stability. Suggested by Seekers.
- Fixed a vanilla bug where enemy ships were deployed progressively from smallest to largest. Enemy fleets now maintain a balanced composition throughout the entire battle.
- Refactored OpenGL wrapper for better compatibility with certain mods.

v0.6.5

- Improved rendering performance.

v0.6.4

- Optimized game startup time. Performance issue reported by Bûğäţţï Êçhëłøñ.
- Fixed occasional freezes and crashes during game saving/loading. Many thanks to Hyperkayak and Zavek for help with debugging the issue!
- Fixed a vanilla race condition that could cause java.lang.ClassCastException during sound loading at game startup. Reported by Bûğäţţï Êçhëłøñ.
- Implemented missing glGetInteger overload required by Moci Ship Pack. Incompatibility reported by Mycophobia and HoeHarto, Likely Sided With VOC.

v0.6.3

- Fixed all cases of background flicker when saving and loading the game.
- Fixed a ClassNotFoundException crash when interacting with the Emergent Threats Circumfix station. Reported by AudioMat.

v0.6.2

- Fixed an issue where certain modded resources failed to load when the game was running on systems using the Turkish locale (and possibly other locales). Reported by Star☆Child.
- Fixed a visual error where Kinetic Fragment glow animation was replaced by a white square. Reported by niko the cool elongated, Slubernoob, Vanshilar and others.

v0.6.1

- Fixed asynchronous pipeline stall when calling Crabshack radiance plugin. Reported by Slubernoob.
- Fixed an issue where some missions would not load correctly. Reported by Crablobab.
- Fixed a race condition where the game would crash randomly during initialization and report a missing resource. Reported by several users. 

v0.6.0

- Removed unnecessary JVM arguments. This should result in performance and stability improvements.
- Fixed asynchronous pipeline stall that could occur when defining new OpenGL textures every frame. Reported by rolfosian.
- Optimized game startup time.
- Osiris Alliance, Diamond Legacy and other mods that call OpenGL from Janino-compiled Java source are now supported. 

v0.5.3

- Fixed a Ship hull spec not found crash that occurred when loading Machina Void Shipyards Armaa Expansion Patch. Reported by nghi.casual.

v0.5.2

- Fixed a race condition in vanilla code that could cause ClassNotFoundException at game startup.
- Optimized game startup time. The game now loads faster and uses less memory.
- Added profiler.
- Added support for Moci Ship Pack. Incompatibility reported by memebfgpgn.
- Added support for ruddygreat widely stolen PonderableOrb class. Orbs are now 100% more ponderable. Incompatibility reported by Chikanuk.

v0.5.1

- Fixed asynchronous pipeline stall when using Advanced Gunnery Control configuration UI. Reported by niko the cool elongated.
- Fixed a java.lang.reflect.InvocationTargetException when exporting AotD Seats of Power timeline. Reported by orange.
- Fixed several issues related to loading files during the game startup. Reported by Bûğäţţï Êçhëłøñ.

v0.5.0

- Reworked vanilla script loading code. This should improve stability and reduce random crashes during game startup.
- Optimized game startup time. The game now loads up to 25% faster.
- Added Fast Rendering version string to the displayed Starsector version.

v0.4.7

- Added support for Rigel Security. Incompatibility reported by Kujisawa Zimberman.
- Fixed a java.lang.NoSuchMethodError exception when using BoxUtil with OpenCL enabled. Reported by Acid.

v0.4.6

- Added support for Farsight Drive. Incompatibility reported by Kujisawa Zimberman.
- Added support for bootleg CMUtils. Official CMUtils are still incompatible.

v0.4.5

- Fixed visual errors affecting text display and other entities. Reported by Notice of Service Termination, Choptimist, Kujisawa Zimberman and Dwarden.
- Added Fast Renderer custom icon, designed by Bûğäţţï Êçhëłøñ. 

v0.4.4

- Added support for BoxUtil 1.4.8. Incompatibility reported by several users.
- Added support for UIUtil. Incompatibility reported Dwarden.

v0.4.3

- Added support for Unnamed Fleet Presets mod. Incompatibility reported by Bûğäţţï Êçhëłøñ.
- Fixed a race condition that could occasionally cause the game to crash during loading. Reported by Bûğäţţï Êçhëłøñ.
- Fixed an Asynchronous pipeline stall that could crash the game when using Console Commands on a GPU other than Intel. Reported by Rayden_Solo.

v0.4.2

- Fixed crashes and visual errors in BoxUtil test mission. Reported by Rrewin.

v0.4.1

- Added experimental support for BoxUtil. Tested with Loulan Industries and the default BoxUtil configuration.

v0.4.0

- Improved the installation method: vanilla JAR files no longer need to be replaced, and Fast Rendering is now enabled via a dedicated .bat file. Suggested by Lukas.
- Added support for Portrait Replacer by CombustibleLemon. Incompatibility reported by Versil.

v0.3.6

- Fixed visual errors when rendering the Combat Radar. Reported by Bûğäţţï Êçhëłøñ.

v0.3.5

- Fixed the "RuntimeException: Unknown constant tag 51" crash at game startup when loading Particle Engine classes. Reported by Bûğäţţï Êçhëłøñ.
- Fixed a race condition in Starsector’s texture loading code, which could cause an IllegalArgumentException at startup or intermittent visual errors. Issue reported by Seekers, Dakkadakka, float, and LujaCro.
- Added support for Transfer All Items. Incompatibility reported by Minh.

v0.3.4

- Fixed an "IllegalStateException: Unsupported buffer type: null" crash at game startup. Reported by LujaCro and Seekers.

v0.3.3

- Increased frame sync resolution from milliseconds to microseconds in campaign.
- Fixed a RuntimeException when using AI Tweaks shield assist. Reported by Minh.
- Fixed asynchronous pipeline stalls caused by GL11.glFinish calls. Reported by Minh.
- Fixed visual errors that would appear after opening the AoTD Vaults of Knowledge Special Projects tab. Reported by Dakkadakka.
- Improved logging when GL11.glTexImage2D throws an exception. This will make it easier to diagnose the IllegalArgumentException crash at startup reported by float and LujaCro.  

v0.3.2

- Fixed GL11.glColor3ub to no longer expect an alpha parameter. Reported by float.
- Fixed an EXCEPTION_ACCESS_VIOLATION when rendering LazyFont from LazyLib. Reported by float.
- Fixed an IllegalArgumentException when loading textures at startup. Reported by float.

v0.3.1

- Added support for Starhammer 40K: Persean Expedition. Incompatibility reported by SanityAdrift.
- Added support for Ship Mastery System. Incompatibility reported by Levidos and YukiM.
- Fixed an ArrayIndexOutOfBoundsException when many vertices were being displayed. Reported by Ubernoob.

v0.3.0

- Increased frame sync resolution from milliseconds to microseconds. This removes visible stutter in smooth motion as long as FPS matches (or divides evenly into) the monitor refresh rate. Change applies only in combat, not campaign.
- Reduced main/render thread synchronization overhead, improving performance by a few percent. 
- Added support for Combat Radar. Incompatibility reported by Bûğäţţï Êçhëłøñ.

v0.2.1

- Added support for Combat Chatter. Incompatibility reported by SanityAdrift.
- Added support for Nexerelin. Incompatibility reported by DreadfulDrifter.

v0.2.0

- Added support for Particle Engine.

v0.1.1

- Fixed visual glitches on damage decals in fleet view when the "forceNoVBO" option is disabled in the Starsector config.
- Fixed asynchronous pipeline stall when using Console Commands. Reported by Ubernoob.
- Fixed asynchronous pipeline stall when entering RAT Abyssal Depths. Reported by Lukas.
- Fixed a EmptyStackException when using QoL Pack Ship Direction Marker. Reported by Seekers.

v0.1.0

- Added support for GraphicsLib, including shaders. Note: GraphicsLib is still slow and may reduce FPS.
- Added support for Fast Engine Rendering. It’s not faster than vanilla.
- Added support for "forceNoVBO": false in Starsector config. May cause visual glitches with damage decals in fleet view.
- Added support for Unthemed Weapons Collection.
- Added support for various other mods.
- Improved performance.
- Significantly improved error reporting.
- Fixed errors in Officer Retrain tab rendering. Reported by Ubernoob.

v0.0.0

- Initial version.
