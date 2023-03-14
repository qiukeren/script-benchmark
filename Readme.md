### Generate:2023-03-14 16:53:41

### Generate:Oracle Corporation 17.0.2

|  LANGUAGE  |   SCRIPT RUNTIME    |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|---------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn             | fibonacci       |    10 |        1.958 | 195.83S / 100000 |
| javascript | nashorn (Compiled)  | fibonacci       |    10 |        0.004 | 0.37S / 100000   |
| javascript | graal.js            | fibonacci       |    10 |        0.787 | 78.67S / 100000  |
| javascript | graal.js (Compiled) | fibonacci       |    10 |        0.024 | 2.41S / 100000   |
| javascript | rhino               | fibonacci       |    10 |        0.966 | 96.62S / 100000  |
| javascript | rhino (Compiled)    | fibonacci       |    10 |        0.025 | 2.50S / 100000   |
| javascript | nashorn             | fibonacci       |    40 |     1103.921 | 500.08S / 453    |
| javascript | nashorn (Compiled)  | fibonacci       |    40 |     1288.172 | 501.10S / 389    |
| javascript | graal.js            | fibonacci       |    40 |    28964.048 | 521.35S / 18     |
| javascript | graal.js (Compiled) | fibonacci       |    40 |    28953.188 | 521.16S / 18     |
| javascript | rhino               | fibonacci       |    40 |    40002.781 | 520.04S / 13     |
| javascript | rhino (Compiled)    | fibonacci       |    40 |    40177.266 | 522.30S / 13     |
| javascript | nashorn             | basicarray      |       |        1.727 | 172.75S / 100000 |
| javascript | nashorn (Compiled)  | basicarray      |       |        0.004 | 0.37S / 100000   |
| javascript | graal.js            | basicarray      |       |        0.720 | 72.04S / 100000  |
| javascript | graal.js (Compiled) | basicarray      |       |        0.012 | 1.21S / 100000   |
| javascript | rhino               | basicarray      |       |        0.930 | 93.03S / 100000  |
| javascript | rhino (Compiled)    | basicarray      |       |        0.004 | 0.42S / 100000   |
| javascript | nashorn             | basicoperations |       |        1.178 | 117.84S / 100000 |
| javascript | nashorn (Compiled)  | basicoperations |       |        0.001 | 0.14S / 100000   |
| javascript | graal.js            | basicoperations |       |        0.667 | 66.72S / 100000  |
| javascript | graal.js (Compiled) | basicoperations |       |        0.004 | 0.37S / 100000   |
| javascript | rhino               | basicoperations |       |        0.866 | 86.57S / 100000  |
| javascript | rhino (Compiled)    | basicoperations |       |        0.003 | 0.31S / 100000   |
| python     | jython              | fibonacci       |    10 |        0.927 | 92.73S / 100000  |
| python     | jython (Compiled)   | fibonacci       |    10 |        0.017 | 1.69S / 100000   |
| python     | jython              | fibonacci       |    40 |    21039.657 | 504.95S / 24     |
| python     | jython (Compiled)   | fibonacci       |    40 |    20520.237 | 513.01S / 25     |
| python     | jython              | basicoperations |       |        0.695 | 69.46S / 100000  |
| python     | jython (Compiled)   | basicoperations |       |        0.005 | 0.53S / 100000   |
| lua        | luaj                | fibonacci       |    10 |        0.110 | 10.95S / 100000  |
| lua        | luaj (Compiled)     | fibonacci       |    10 |        0.029 | 2.89S / 100000   |
| lua        | luaj                | fibonacci       |    40 |    54388.332 | 543.88S / 10     |
| lua        | luaj (Compiled)     | fibonacci       |    40 |    54234.153 | 542.34S / 10     |
| aviator    | aviator             | fibonacci       |    10 |        2.517 | 251.65S / 100000 |
| aviator    | aviator (Compiled)  | fibonacci       |    10 |        0.215 | 21.46S / 100000  |
| aviator    | aviator             | fibonacci       |    40 |   390700.894 | 781.40S / 2      |
| aviator    | aviator (Compiled)  | fibonacci       |    40 |   309667.766 | 619.34S / 2      |
| groovy     | groovy              | fibonacci       |    10 |        2.868 | 286.77S / 100000 |
| groovy     | groovy (Compiled)   | fibonacci       |    10 |        0.134 | 13.44S / 100000  |
| groovy     | groovy              | fibonacci       |    40 |    25442.254 | 508.85S / 20     |
| groovy     | groovy (Compiled)   | fibonacci       |    40 |    20400.721 | 510.02S / 25     |
| ruby       | jruby               | fibonacci       |    10 |        0.574 | 57.40S / 100000  |
| ruby       | jruby (Compiled)    | fibonacci       |    10 |        0.324 | 32.38S / 100000  |
| ruby       | jruby               | fibonacci       |    40 |        0.364 | 36.36S / 100000  |
| ruby       | jruby (Compiled)    | fibonacci       |    40 |        0.320 | 32.01S / 100000  |
| kotlin     | kotlin              | fibonacci       |    10 |      518.405 | 500.26S / 965    |
| kotlin     | kotlin (Compiled)   | fibonacci       |    10 |        0.039 | 3.93S / 100000   |
| kotlin     | kotlin              | fibonacci       |    40 |      993.226 | 500.59S / 504    |
| kotlin     | kotlin (Compiled)   | fibonacci       |    40 |      583.594 | 500.14S / 857    |
| scala      | scala               | fibonacci       |    10 |       83.229 | 500.12S / 6009   |
| scala      | scala               | fibonacci       |    40 |      888.797 | 500.39S / 563    |
| beanshell  | beanshell 2.0b6     | fibonacci       |    10 |        0.970 | 97.01S / 100000  |


### Generate:Oracle Corporation 1.8.0_342

|  LANGUAGE  |       SCRIPT RUNTIME       |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|----------------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn embedded           | fibonacci       |    10 |        2.454 | 245.38S / 100000 |
| javascript | nashorn embedded(Compiled) | fibonacci       |    10 |        0.003 | 0.34S / 100000   |
| javascript | graal.js                   | fibonacci       |    10 |        0.689 | 68.92S / 100000  |
| javascript | graal.js (Compiled)        | fibonacci       |    10 |        0.022 | 2.25S / 100000   |
| javascript | rhino                      | fibonacci       |    10 |        1.212 | 121.19S / 100000 |
| javascript | rhino (Compiled)           | fibonacci       |    10 |        0.028 | 2.84S / 100000   |
| javascript | nashorn embedded           | fibonacci       |    40 |     1027.187 | 500.24S / 487    |
| javascript | nashorn embedded(Compiled) | fibonacci       |    40 |     1183.225 | 500.50S / 423    |
| javascript | graal.js                   | fibonacci       |    40 |    33635.765 | 504.54S / 15     |
| javascript | graal.js (Compiled)        | fibonacci       |    40 |    33428.590 | 501.43S / 15     |
| javascript | rhino                      | fibonacci       |    40 |    50880.723 | 508.81S / 10     |
| javascript | rhino (Compiled)           | fibonacci       |    40 |    49386.387 | 543.25S / 11     |
| javascript | nashorn embedded           | basicarray      |       |        2.525 | 252.47S / 100000 |
| javascript | nashorn embedded(Compiled) | basicarray      |       |        0.003 | 0.29S / 100000   |
| javascript | graal.js                   | basicarray      |       |        0.644 | 64.39S / 100000  |
| javascript | graal.js (Compiled)        | basicarray      |       |        0.009 | 0.88S / 100000   |
| javascript | rhino                      | basicarray      |       |        1.183 | 118.29S / 100000 |
| javascript | rhino (Compiled)           | basicarray      |       |        0.003 | 0.30S / 100000   |
| javascript | nashorn embedded           | basicoperations |       |        2.121 | 212.06S / 100000 |
| javascript | nashorn embedded(Compiled) | basicoperations |       |        0.001 | 0.11S / 100000   |
| javascript | graal.js                   | basicoperations |       |        0.615 | 61.47S / 100000  |
| javascript | graal.js (Compiled)        | basicoperations |       |        0.002 | 0.23S / 100000   |
| javascript | rhino                      | basicoperations |       |        0.959 | 95.94S / 100000  |
| javascript | rhino (Compiled)           | basicoperations |       |        0.003 | 0.26S / 100000   |
| python     | jython                     | fibonacci       |    10 |        1.130 | 112.96S / 100000 |
| python     | jython (Compiled)          | fibonacci       |    10 |        0.016 | 1.59S / 100000   |
| python     | jython                     | fibonacci       |    40 |    21683.531 | 520.40S / 24     |
| python     | jython (Compiled)          | fibonacci       |    40 |    21573.244 | 517.76S / 24     |
| python     | jython                     | basicoperations |       |        1.150 | 114.95S / 100000 |
| python     | jython (Compiled)          | basicoperations |       |        0.005 | 0.52S / 100000   |
| lua        | luaj                       | fibonacci       |    10 |        0.119 | 11.86S / 100000  |
| lua        | luaj (Compiled)            | fibonacci       |    10 |        0.034 | 3.42S / 100000   |
| lua        | luaj                       | fibonacci       |    40 |    63923.947 | 511.39S / 8      |
| lua        | luaj (Compiled)            | fibonacci       |    40 |    64592.842 | 516.74S / 8      |
| aviator    | aviator                    | fibonacci       |    10 |        5.285 | 500.01S / 94613  |
| aviator    | aviator (Compiled)         | fibonacci       |    10 |        1.035 | 103.49S / 100000 |
| aviator    | aviator                    | fibonacci       |    40 |   314167.253 | 628.33S / 2      |
| aviator    | aviator (Compiled)         | fibonacci       |    40 |   313969.652 | 627.94S / 2      |
| groovy     | groovy                     | fibonacci       |    10 |        6.254 | 500.00S / 79953  |
| groovy     | groovy (Compiled)          | fibonacci       |    10 |        0.078 | 7.79S / 100000   |
| groovy     | groovy                     | fibonacci       |    40 |    16803.448 | 504.10S / 30     |
| groovy     | groovy (Compiled)          | fibonacci       |    40 |    17205.659 | 516.17S / 30     |
| ruby       | jruby                      | fibonacci       |    10 |        0.733 | 73.34S / 100000  |
| ruby       | jruby (Compiled)           | fibonacci       |    10 |        0.267 | 26.75S / 100000  |
| ruby       | jruby                      | fibonacci       |    40 |        0.298 | 29.79S / 100000  |
| ruby       | jruby (Compiled)           | fibonacci       |    40 |        0.262 | 26.24S / 100000  |
| kotlin     | kotlin                     | fibonacci       |    10 |      421.070 | 500.23S / 1188   |
| kotlin     | kotlin (Compiled)          | fibonacci       |    10 |        0.064 | 6.45S / 100000   |
| kotlin     | kotlin                     | fibonacci       |    40 |     1013.155 | 502.53S / 496    |
| kotlin     | kotlin (Compiled)          | fibonacci       |    40 |      581.713 | 500.27S / 860    |
| scala      | scala                      | fibonacci       |    10 |       49.411 | 500.04S / 10120  |
| scala      | scala                      | fibonacci       |    40 |      856.776 | 500.36S / 584    |
| beanshell  | beanshell 2.0b6            | fibonacci       |    10 |        1.684 | 168.38S / 100000 |


