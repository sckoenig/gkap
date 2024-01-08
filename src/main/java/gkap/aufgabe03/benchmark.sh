#!/bin/bash

# filter options to extract the values exact from one method
METHOD_NAME=gkap.aufgabe03.Main.run

# remove all old results
rm -rf joularjx-result

JAR=gkap.jar
JOULAR_JAR=joularjx-2.8.1.jar
POINTS=(100 1000 1000 1000 1000 10000 10000 10000 10000)
EDGES=(3000 100000 400000 600000 800000 1000000 4000000 6000000 8000000)

# measuring for different graph sizes begins here
for i in $(seq 0 ${#POINTS[@]});
do
    # create csv_i with header
    RESULT=A_G03_$i.csv
    echo "Team,Graphtyp,Kantenanzahl,Rechner,Tool" > "$RESULT"
    echo "A_G03,Multigraph,${EDGES[i]},Intel Core i7-8850H CPU @ 2.60GHz,Joularjx 2.8.1" >> "$RESULT"
    echo ",Energieverbrauch" >> "$RESULT"
    echo "Durchlauf,Joule,Millisekunden" >> "$RESULT"

    # create graph for node and edge count of  i
    rm euler.grph
    java -jar $JAR -gen "${POINTS[$i]}" "${EDGES[$i]}"

    # warm up
    for j in $(seq 1 3);
    do
        java -javaagent:$JOULAR_JAR -jar $JAR >/dev/null2>&1
    done
    rm -rf joularjx-result

    for j in $(seq 1 10);
    do
        # get run time measurement from jar
        TIME_MEASUREMENT=$(java -javaagent:$JOULAR_JAR -jar $JAR)

        # grep filtered energy from joularjx generated .csv file
        ENERGY_CSV=$(find . -name "*filtered-methods-energy.csv")
        ENERGY_METHOD=$(grep $METHOD_NAME "$ENERGY_CSV" | grep -oP "\d*.\d*$")

        # write j, time, energy into csv result file
        echo "$j,$ENERGY_METHOD,$TIME_MEASUREMENT" >> "$RESULT"

        # remove csv file to avoid the grep filter finding multiple values
        rm "$ENERGY_CSV"
    done
done
