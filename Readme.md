### Generate:2023-03-12 05:28:29

### Generate:Oracle Corporation 17.0.2

|  LANGUAGE  |         SCRIPT RUNTIME         |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER     |
|------------|--------------------------------|-----------------|-------|--------------|-----------------|
| javascript | nashorn                        | fibonacci       |    10 |        1.903 | 50.00S / 26279  |
| javascript | nashorn (Singleton)            | fibonacci       |    10 |        0.002 | 0.20S / 100000  |
| javascript | graal.js                       | fibonacci       |    10 |        0.462 | 46.19S / 100000 |
| javascript | graal.js (Singleton)           | fibonacci       |    10 |        0.025 | 2.50S / 100000  |
| javascript | rhino 1.7.14                   | fibonacci       |    10 |        1.086 | 50.00S / 46039  |
| javascript | rhino 1.7.14(Singleton)        | fibonacci       |    10 |        0.018 | 1.75S / 100000  |
| javascript | nashorn                        | fibonacci       |    40 |     1118.898 | 50.35S / 45     |
| javascript | nashorn (Singleton)            | fibonacci       |    40 |     1328.281 | 50.47S / 38     |
| javascript | graal.js                       | fibonacci       |    40 |    27112.796 | 54.23S / 2      |
| javascript | graal.js (Singleton)           | fibonacci       |    40 |    27016.543 | 54.03S / 2      |
| javascript | rhino 1.7.14                   | fibonacci       |    40 |    28065.336 | 56.13S / 2      |
| javascript | rhino 1.7.14(Singleton)        | fibonacci       |    40 |    27997.578 | 56.00S / 2      |
| javascript | nashorn                        | basicarray      |       |        1.720 | 50.00S / 29064  |
| javascript | nashorn (Singleton)            | basicarray      |       |        0.002 | 0.23S / 100000  |
| javascript | graal.js                       | basicarray      |       |        0.454 | 45.43S / 100000 |
| javascript | graal.js (Singleton)           | basicarray      |       |        0.009 | 0.92S / 100000  |
| javascript | rhino 1.7.14                   | basicarray      |       |        1.000 | 50.00S / 49999  |
| javascript | rhino 1.7.14(Singleton)        | basicarray      |       |        0.002 | 0.24S / 100000  |
| javascript | nashorn                        | basicoperations |       |        1.182 | 50.00S / 42302  |
| javascript | nashorn (Singleton)            | basicoperations |       |        0.001 | 0.09S / 100000  |
| javascript | graal.js                       | basicoperations |       |        0.426 | 42.57S / 100000 |
| javascript | graal.js (Singleton)           | basicoperations |       |        0.002 | 0.18S / 100000  |
| javascript | rhino 1.7.14                   | basicoperations |       |        1.260 | 50.00S / 39675  |
| javascript | rhino 1.7.14(Singleton)        | basicoperations |       |        0.002 | 0.15S / 100000  |
| python     | jython 2.7.3                   | fibonacci       |    10 |        0.877 | 50.07S / 57090  |
| python     | jython 2.7.3(Singleton)        | fibonacci       |    10 |        0.021 | 2.12S / 100000  |
| python     | jython 2.7.3                   | fibonacci       |    40 |    19658.419 | 58.98S / 3      |
| python     | jython 2.7.3(Singleton)        | fibonacci       |    40 |    20504.896 | 61.51S / 3      |
| python     | jython 2.7.3                   | basicoperations |       |        0.792 | 50.00S / 63105  |
| python     | jython 2.7.3(Singleton)        | basicoperations |       |        0.004 | 0.42S / 100000  |
| lua        | luaj                           | fibonacci       |    10 |        0.090 | 8.97S / 100000  |
| lua        | luaj (Singleton)               | fibonacci       |    10 |        0.029 | 2.90S / 100000  |
| lua        | luaj                           | fibonacci       |    40 |    53838.430 | 53.84S / 1      |
| lua        | luaj (Singleton)               | fibonacci       |    40 |    52687.064 | 52.69S / 1      |
| aviator    | aviator                        | fibonacci       |    40 |   305228.089 | 305.23S / 1     |
| aviator    | aviator (Singleton)            | fibonacci       |    40 |   304066.789 | 304.07S / 1     |
| groovy     | groovy 4.0.9                   | fibonacci       |    10 |        3.399 | 50.00S / 14710  |
| groovy     | groovy 4.0.9(Singleton)        | fibonacci       |    10 |        0.104 | 10.35S / 100000 |
| groovy     | groovy 4.0.9                   | fibonacci       |    40 |    17688.446 | 53.07S / 3      |
| groovy     | groovy 4.0.9(Singleton)        | fibonacci       |    40 |    18970.230 | 56.91S / 3      |
| ruby       | jruby                          | fibonacci       |    10 |        0.404 | 40.39S / 100000 |
| ruby       | jruby (Singleton)              | fibonacci       |    10 |        0.320 | 32.01S / 100000 |
| ruby       | jruby                          | fibonacci       |    40 |        0.355 | 35.46S / 100000 |
| ruby       | jruby (Singleton)              | fibonacci       |    40 |        0.317 | 31.73S / 100000 |
| beanshell  | beanshell 2.0b6 2016-02-05     | fibonacci       |    10 |        8.444 | 50.00S / 5922   |
|            | 05:16:19                       |                 |       |              |                 |


### Generate:Oracle Corporation 1.8.0_342

|  LANGUAGE  |         SCRIPT RUNTIME         |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER     |
|------------|--------------------------------|-----------------|-------|--------------|-----------------|
| javascript | nashorn embedded               | fibonacci       |    10 |        2.256 | 50.00S / 22163  |
| javascript | nashorn embedded(Singleton)    | fibonacci       |    10 |        0.003 | 0.31S / 100000  |
| javascript | graal.js                       | fibonacci       |    10 |        0.526 | 50.00S / 95104  |
| javascript | graal.js (Singleton)           | fibonacci       |    10 |        0.026 | 2.57S / 100000  |
| javascript | rhino 1.7.14                   | fibonacci       |    10 |        1.137 | 50.00S / 43984  |
| javascript | rhino 1.7.14(Singleton)        | fibonacci       |    10 |        0.020 | 1.97S / 100000  |
| javascript | nashorn embedded               | fibonacci       |    40 |     1055.020 | 50.64S / 48     |
| javascript | nashorn embedded(Singleton)    | fibonacci       |    40 |     1221.987 | 50.10S / 41     |
| javascript | graal.js                       | fibonacci       |    40 |    37927.512 | 75.86S / 2      |
| javascript | graal.js (Singleton)           | fibonacci       |    40 |    37956.565 | 75.91S / 2      |
| javascript | rhino 1.7.14                   | fibonacci       |    40 |    35629.642 | 71.26S / 2      |
| javascript | rhino 1.7.14(Singleton)        | fibonacci       |    40 |    35467.022 | 70.93S / 2      |
| javascript | nashorn embedded               | basicarray      |       |        2.557 | 50.00S / 19556  |
| javascript | nashorn embedded(Singleton)    | basicarray      |       |        0.002 | 0.19S / 100000  |
| javascript | graal.js                       | basicarray      |       |        0.467 | 46.66S / 100000 |
| javascript | graal.js (Singleton)           | basicarray      |       |        0.044 | 4.37S / 100000  |
| javascript | rhino 1.7.14                   | basicarray      |       |        1.223 | 50.00S / 40869  |
| javascript | rhino 1.7.14(Singleton)        | basicarray      |       |        0.003 | 0.28S / 100000  |
| javascript | nashorn embedded               | basicoperations |       |        2.303 | 50.00S / 21713  |
| javascript | nashorn embedded(Singleton)    | basicoperations |       |        0.001 | 0.08S / 100000  |
| javascript | graal.js                       | basicoperations |       |        0.453 | 45.35S / 100000 |
| javascript | graal.js (Singleton)           | basicoperations |       |        0.002 | 0.18S / 100000  |
| javascript | rhino 1.7.14                   | basicoperations |       |        1.015 | 50.00S / 49270  |
| javascript | rhino 1.7.14(Singleton)        | basicoperations |       |        0.002 | 0.16S / 100000  |
| python     | jython 2.7.3                   | fibonacci       |    10 |        1.082 | 50.00S / 46228  |
| python     | jython 2.7.3(Singleton)        | fibonacci       |    10 |        0.014 | 1.37S / 100000  |
| python     | jython 2.7.3                   | fibonacci       |    40 |    20450.909 | 61.35S / 3      |
| python     | jython 2.7.3(Singleton)        | fibonacci       |    40 |    20499.482 | 61.50S / 3      |
| python     | jython 2.7.3                   | basicoperations |       |        1.016 | 50.00S / 49203  |
| python     | jython 2.7.3(Singleton)        | basicoperations |       |        0.003 | 0.31S / 100000  |
| lua        | luaj                           | fibonacci       |    10 |        0.098 | 9.79S / 100000  |
| lua        | luaj (Singleton)               | fibonacci       |    10 |        0.034 | 3.45S / 100000  |
| lua        | luaj                           | fibonacci       |    40 |    64256.713 | 64.26S / 1      |
| lua        | luaj (Singleton)               | fibonacci       |    40 |    64919.736 | 64.92S / 1      |
| aviator    | aviator                        | fibonacci       |    40 |   254217.004 | 254.22S / 1     |
| aviator    | aviator (Singleton)            | fibonacci       |    40 |   260634.236 | 260.63S / 1     |
| groovy     | groovy 4.0.9                   | fibonacci       |    10 |        4.168 | 50.00S / 11996  |
| groovy     | groovy 4.0.9(Singleton)        | fibonacci       |    10 |        0.075 | 7.45S / 100000  |
| groovy     | groovy 4.0.9                   | fibonacci       |    40 |    17415.600 | 52.25S / 3      |
| groovy     | groovy 4.0.9(Singleton)        | fibonacci       |    40 |    17434.384 | 52.30S / 3      |
| ruby       | jruby                          | fibonacci       |    10 |        0.406 | 40.56S / 100000 |
| ruby       | jruby (Singleton)              | fibonacci       |    10 |        0.284 | 28.38S / 100000 |
| ruby       | jruby                          | fibonacci       |    40 |        0.300 | 30.01S / 100000 |
| ruby       | jruby (Singleton)              | fibonacci       |    40 |        0.267 | 26.69S / 100000 |
| beanshell  | beanshell 2.0b6 2016-02-05     | fibonacci       |    10 |       10.385 | 50.00S / 4815   |
|            | 05:16:19                       |                 |       |              |                 |


