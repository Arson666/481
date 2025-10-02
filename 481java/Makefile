JAVAC = javac
JAVA = java
MAIN_CLASS = simulator

# Compile the Java source file
$(MAIN_CLASS).class: $(MAIN_CLASS).java
	$(JAVAC) $<

# Run the Java program
run: $(MAIN_CLASS).class
	$(JAVA) $(MAIN_CLASS)

# Clean the compiled files
clean:
	rm -f $(MAIN_CLASS).class GatewayNode.class SensorNode.class Target.class
	rm -rf out

# Default target
all: $(MAIN_CLASS).class

.PHONY: run clean

