# Interface for the model railway 4.1

The main task of the interface is to handle the communication between SCCharts and pyRailwayD. This is achieved by compiling lean SCCharts to Java code using [KiCoOO](https://github.com/kieler/KiCoOO/). 

## Installation
before use make sure you downloaded all submodules:
```bash
git submodule update --init --recursive
```

Next: installing kico (not `KiCoOO`) which is needed to compile the SCCharts to a JSON file that `KiCoOO` accepts. Click on the latest completed workflow [here](https://github.com/kieler/semantics/actions?query=branch%3Adam%2Fjson) and scroll all the way down. Then download the artefact `KIELER Compiler CLI Jar`, extract the `kico.jar` and place it in the project root directory.

## How to use
```bash
bash compile_sctx.sh /path/to/your/sctx/file.sctx
mvn install
```

You can find the compiled `.jar` in `target/interface.jar`.

The executable jar uses `Main` as its default entrypoint. To build it with another entrypoint:
```bash
mvn install -Dmain.class=Cli
```

## How to build an SCChart for the model railway
A template for all required inputs/outputs can be found here `charts/interface.sctx`.

## Switch between simulation and real hardware
For the `Main.java` you can simply run the `interface.jar` with the as `java -jar interface.jar simulation|hardware testTrack|railway`. The default is the simulation for the railway.

For the `Cli.java` you can switch between simulation and real hardware by changing the line in the code.
Change the line `RailwayManager railwayManager = new RailwayManager(conf.simulationAddresses);` in `Cli.java` to `RailwayManager railwayManager = new RailwayManager(conf.railwayAddresses);` to switch between simulation and real hardware.

## Current architecture of the model railway
`RailBlocks -> RailSL -> lean SCCharts -> java -> pyRailwayD -> Arduinos`
