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
You need to reference the chart `charts/interface.sctx`. The chart defines all inputs/outputs that are being used to communicate with the model railway. We highly recommend to not modify this chart, but instead create a new chart that references the interface chart. Please name this chart `controller.sctx`, as right now KiCoOO doesn't support renaming charts.

## Switch between simulation and real hardware
Change the line `RailwayManager railwayManager = new RailwayManager(conf.simulationAddresses);` in `Main.java` or `Cli.java` to `RailwayManager railwayManager = new RailwayManager(conf.railwayAddresses);` to switch between simulation and real hardware. Then run `mvn install` again to rebuild the jar.

## Current architecture of the model railway
`RailBlocks -> RailSL -> lean SCCharts -> java -> pyRailwayD -> Arduinos`
