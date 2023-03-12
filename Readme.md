### Generate:2023-03-12 11:40:43

### Generate:Oracle Corporation 17.0.2

|  LANGUAGE  |         SCRIPT RUNTIME         |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|--------------------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn                        | fibonacci       |    10 |        1.811 | 181.11S / 100000 |
| javascript | nashorn (Singleton)            | fibonacci       |    10 |        0.002 | 0.15S / 100000   |
| javascript | graal.js                       | fibonacci       |    10 |        0.452 | 45.17S / 100000  |
| javascript | graal.js (Singleton)           | fibonacci       |    10 |        0.020 | 1.98S / 100000   |
| javascript | rhino 1.7.14                   | fibonacci       |    10 |        0.970 | 97.03S / 100000  |
| javascript | rhino 1.7.14(Singleton)        | fibonacci       |    10 |        0.017 | 1.67S / 100000   |
| javascript | nashorn                        | fibonacci       |    40 |     1129.821 | 500.51S / 443    |
| javascript | nashorn (Singleton)            | fibonacci       |    40 |     1344.297 | 500.08S / 372    |
| javascript | graal.js                       | fibonacci       |    40 |    28654.155 | 515.77S / 18     |
| javascript | graal.js (Singleton)           | fibonacci       |    40 |    28654.009 | 515.77S / 18     |
| javascript | rhino 1.7.14                   | fibonacci       |    40 |    28637.463 | 515.47S / 18     |
| javascript | rhino 1.7.14(Singleton)        | fibonacci       |    40 |    28831.167 | 518.96S / 18     |
| javascript | nashorn                        | basicarray      |       |        1.694 | 169.44S / 100000 |
| javascript | nashorn (Singleton)            | basicarray      |       |        0.003 | 0.26S / 100000   |
| javascript | graal.js                       | basicarray      |       |        0.434 | 43.35S / 100000  |
| javascript | graal.js (Singleton)           | basicarray      |       |        0.008 | 0.79S / 100000   |
| javascript | rhino 1.7.14                   | basicarray      |       |        1.039 | 103.95S / 100000 |
| javascript | rhino 1.7.14(Singleton)        | basicarray      |       |        0.004 | 0.41S / 100000   |
| javascript | nashorn                        | basicoperations |       |        1.210 | 121.02S / 100000 |
| javascript | nashorn (Singleton)            | basicoperations |       |        0.001 | 0.08S / 100000   |
| javascript | graal.js                       | basicoperations |       |        0.409 | 40.87S / 100000  |
| javascript | graal.js (Singleton)           | basicoperations |       |        0.002 | 0.19S / 100000   |
| javascript | rhino 1.7.14                   | basicoperations |       |        0.985 | 98.54S / 100000  |
| javascript | rhino 1.7.14(Singleton)        | basicoperations |       |        0.002 | 0.18S / 100000   |
| python     | jython 2.7.3                   | fibonacci       |    10 |        0.928 | 92.83S / 100000  |
| python     | jython 2.7.3(Singleton)        | fibonacci       |    10 |        0.014 | 1.43S / 100000   |
| python     | jython 2.7.3                   | fibonacci       |    40 |    21627.207 | 519.05S / 24     |
| python     | jython 2.7.3(Singleton)        | fibonacci       |    40 |    21908.553 | 503.90S / 23     |
| python     | jython 2.7.3                   | basicoperations |       |        0.824 | 82.45S / 100000  |
| python     | jython 2.7.3(Singleton)        | basicoperations |       |        0.004 | 0.44S / 100000   |
| lua        | luaj                           | fibonacci       |    10 |        0.101 | 10.09S / 100000  |
| lua        | luaj (Singleton)               | fibonacci       |    10 |        0.030 | 2.99S / 100000   |
| lua        | luaj                           | fibonacci       |    40 |    53720.738 | 537.21S / 10     |
| lua        | luaj (Singleton)               | fibonacci       |    40 |    55036.628 | 550.37S / 10     |
| aviator    | aviator                        | fibonacci       |    40 |   300161.748 | 600.32S / 2      |
| aviator    | aviator (Singleton)            | fibonacci       |    40 |   303044.298 | 606.09S / 2      |
| groovy     | groovy 4.0.9                   | fibonacci       |    10 |        3.489 | 348.93S / 100000 |
| groovy     | groovy 4.0.9(Singleton)        | fibonacci       |    10 |        0.113 | 11.32S / 100000  |
| groovy     | groovy 4.0.9                   | fibonacci       |    40 |    17308.943 | 501.96S / 29     |
| groovy     | groovy 4.0.9(Singleton)        | fibonacci       |    40 |    18364.623 | 514.21S / 28     |
| ruby       | jruby                          | fibonacci       |    10 |        0.393 | 39.30S / 100000  |
| ruby       | jruby (Singleton)              | fibonacci       |    10 |        0.310 | 31.00S / 100000  |
| ruby       | jruby                          | fibonacci       |    40 |        0.346 | 34.56S / 100000  |
| ruby       | jruby (Singleton)              | fibonacci       |    40 |        0.307 | 30.73S / 100000  |
| beanshell  | beanshell 2.0b6 2016-02-05     | fibonacci       |    10 |        7.853 | 500.00S / 63669  |
|            | 05:16:19                       |                 |       |              |                  |


### Generate:Oracle Corporation 1.8.0_342

|  LANGUAGE  |       SCRIPT RUNTIME        |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|-----------------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn embedded            | fibonacci       |    10 |        2.380 | 237.97S / 100000 |
| javascript | nashorn embedded(Singleton) | fibonacci       |    10 |        0.002 | 0.16S / 100000   |
| javascript | graal.js                    | fibonacci       |    10 |        0.500 | 50.04S / 100000  |
| javascript | graal.js (Singleton)        | fibonacci       |    10 |        0.051 | 5.08S / 100000   |
| javascript | rhino 1.7.14                | fibonacci       |    10 |        1.098 | 109.84S / 100000 |
| javascript | rhino 1.7.14(Singleton)     | fibonacci       |    10 |        0.021 | 2.06S / 100000   |
| javascript | nashorn embedded            | fibonacci       |    40 |     1043.237 | 500.75S / 480    |
| javascript | nashorn embedded(Singleton) | fibonacci       |    40 |     1229.023 | 500.21S / 407    |
| javascript | graal.js                    | fibonacci       |    40 |    39227.063 | 509.95S / 13     |
| javascript | graal.js (Singleton)        | fibonacci       |    40 |    38893.798 | 505.62S / 13     |
| javascript | rhino 1.7.14                | fibonacci       |    40 |    37125.767 | 519.76S / 14     |
| javascript | rhino 1.7.14(Singleton)     | fibonacci       |    40 |    37143.175 | 520.00S / 14     |
| javascript | nashorn embedded            | basicarray      |       |        3.039 | 303.86S / 100000 |
| javascript | nashorn embedded(Singleton) | basicarray      |       |        0.002 | 0.19S / 100000   |
| javascript | graal.js                    | basicarray      |       |        0.485 | 48.55S / 100000  |
| javascript | graal.js (Singleton)        | basicarray      |       |        0.007 | 0.69S / 100000   |
| javascript | rhino 1.7.14                | basicarray      |       |        1.276 | 127.58S / 100000 |
| javascript | rhino 1.7.14(Singleton)     | basicarray      |       |        0.003 | 0.26S / 100000   |
| javascript | nashorn embedded            | basicoperations |       |        2.634 | 263.43S / 100000 |
| javascript | nashorn embedded(Singleton) | basicoperations |       |        0.001 | 0.08S / 100000   |
| javascript | graal.js                    | basicoperations |       |        0.421 | 42.11S / 100000  |
| javascript | graal.js (Singleton)        | basicoperations |       |        0.002 | 0.18S / 100000   |
| javascript | rhino 1.7.14                | basicoperations |       |        1.134 | 113.36S / 100000 |
| javascript | rhino 1.7.14(Singleton)     | basicoperations |       |        0.002 | 0.17S / 100000   |
| python     | jython 2.7.3                | fibonacci       |    10 |        1.108 | 110.76S / 100000 |
| python     | jython 2.7.3(Singleton)     | fibonacci       |    10 |        0.013 | 1.32S / 100000   |
| python     | jython 2.7.3                | fibonacci       |    40 |    20776.001 | 519.40S / 25     |
| python     | jython 2.7.3(Singleton)     | fibonacci       |    40 |    20534.367 | 513.36S / 25     |
| python     | jython 2.7.3                | basicoperations |       |        1.144 | 114.39S / 100000 |
| python     | jython 2.7.3(Singleton)     | basicoperations |       |        0.003 | 0.29S / 100000   |
| lua        | luaj                        | fibonacci       |    10 |        0.090 | 9.04S / 100000   |
| lua        | luaj (Singleton)            | fibonacci       |    10 |        0.035 | 3.54S / 100000   |
| lua        | luaj                        | fibonacci       |    40 |    64712.992 | 517.70S / 8      |
| lua        | luaj (Singleton)            | fibonacci       |    40 |    64633.509 | 517.07S / 8      |
| aviator    | aviator                     | fibonacci       |    40 |   258468.979 | 516.94S / 2      |
| aviator    | aviator (Singleton)         | fibonacci       |    40 |   258181.835 | 516.36S / 2      |
| groovy     | groovy 4.0.9                | fibonacci       |    10 |        8.382 | 500.79S / 59746  |
| groovy     | groovy 4.0.9(Singleton)     | fibonacci       |    10 |        2.170 | 216.99S / 100000 |
| groovy     | groovy 4.0.9                | fibonacci       |    40 |   886996.710 | 887.00S / 1      |
| groovy     | groovy 4.0.9(Singleton)     | fibonacci       |    40 |   193437.731 | 580.31S / 3      |
| ruby       | jruby                       | fibonacci       |    10 |        1.292 | 129.16S / 100000 |
| ruby       | jruby (Singleton)           | fibonacci       |    10 |        0.913 | 91.32S / 100000  |
| ruby       | jruby                       | fibonacci       |    40 |        0.889 | 88.88S / 100000  |
| ruby       | jruby (Singleton)           | fibonacci       |    40 |        0.784 | 78.39S / 100000  |
| beanshell  | beanshell 2.0b6             | fibonacci       |    10 |       21.401 | 500.01S / 23364  |


