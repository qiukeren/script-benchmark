### Generate:2023-03-11 15:53:15

### Generate:Oracle Corporation 17.0.2

|  LANGUAGE  |     SCRIPT RUNTIME      |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|-------------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn                 | fibonacci       |    10 |        1.670 | 167.02S / 100000 |
| javascript | nashorn (Singleton)     | fibonacci       |    10 |        0.002 | 0.15S / 100000   |
| javascript | graal.js                | fibonacci       |    10 |        0.453 | 45.26S / 100000  |
| javascript | graal.js (Singleton)    | fibonacci       |    10 |        0.024 | 2.42S / 100000   |
| javascript | rhino 1.7.14            | fibonacci       |    10 |        0.931 | 93.07S / 100000  |
| javascript | rhino 1.7.14(Singleton) | fibonacci       |    10 |        0.016 | 1.62S / 100000   |
| javascript | nashorn                 | fibonacci       |    40 |     1073.210 | 500.12S / 466    |
| javascript | nashorn (Singleton)     | fibonacci       |    40 |     1275.743 | 500.09S / 392    |
| javascript | graal.js                | fibonacci       |    40 |    27727.611 | 526.82S / 19     |
| javascript | graal.js (Singleton)    | fibonacci       |    40 |    27800.434 | 500.41S / 18     |
| javascript | rhino 1.7.14            | fibonacci       |    40 |    27318.972 | 519.06S / 19     |
| javascript | rhino 1.7.14(Singleton) | fibonacci       |    40 |    27162.609 | 516.09S / 19     |
| javascript | nashorn                 | basicarray      |       |        1.577 | 157.69S / 100000 |
| javascript | nashorn (Singleton)     | basicarray      |       |        0.003 | 0.27S / 100000   |
| javascript | graal.js                | basicarray      |       |        0.447 | 44.67S / 100000  |
| javascript | graal.js (Singleton)    | basicarray      |       |        0.006 | 0.65S / 100000   |
| javascript | rhino 1.7.14            | basicarray      |       |        1.014 | 101.43S / 100000 |
| javascript | rhino 1.7.14(Singleton) | basicarray      |       |        0.003 | 0.30S / 100000   |
| javascript | nashorn                 | basicoperations |       |        1.158 | 115.85S / 100000 |
| javascript | nashorn (Singleton)     | basicoperations |       |        0.001 | 0.09S / 100000   |
| javascript | graal.js                | basicoperations |       |        0.418 | 41.81S / 100000  |
| javascript | graal.js (Singleton)    | basicoperations |       |        0.003 | 0.25S / 100000   |
| javascript | rhino 1.7.14            | basicoperations |       |        0.912 | 91.18S / 100000  |
| javascript | rhino 1.7.14(Singleton) | basicoperations |       |        0.002 | 0.16S / 100000   |
| python     | jython 2.7.3            | fibonacci       |    10 |        0.871 | 87.06S / 100000  |
| python     | jython 2.7.3(Singleton) | fibonacci       |    10 |        0.015 | 1.53S / 100000   |
| python     | jython 2.7.3            | fibonacci       |    40 |    19878.923 | 516.85S / 26     |
| python     | jython 2.7.3(Singleton) | fibonacci       |    40 |    20652.512 | 516.31S / 25     |
| python     | jython 2.7.3            | basicoperations |       |        0.771 | 77.06S / 100000  |
| python     | jython 2.7.3(Singleton) | basicoperations |       |        0.004 | 0.37S / 100000   |
| lua        | luaj                    | fibonacci       |    10 |        0.095 | 9.51S / 100000   |
| lua        | luaj (Singleton)        | fibonacci       |    10 |        0.029 | 2.89S / 100000   |
| lua        | luaj                    | fibonacci       |    40 |    53573.978 | 535.74S / 10     |
| lua        | luaj (Singleton)        | fibonacci       |    40 |    53451.208 | 534.51S / 10     |
| aviator    | aviator                 | fibonacci       |    10 |        2.384 | 238.44S / 100000 |
| aviator    | aviator (Singleton)     | fibonacci       |    10 |        0.102 | 10.19S / 100000  |
| aviator    | aviator                 | fibonacci       |    40 |   288135.044 | 576.27S / 2      |
| aviator    | aviator (Singleton)     | fibonacci       |    40 |   279856.003 | 559.71S / 2      |
| javascript | nashorn                 | fibonacci       |    10 |        1.670 | 167.02S / 100000 |
| javascript | nashorn (Singleton)     | fibonacci       |    10 |        0.002 | 0.15S / 100000   |
| javascript | graal.js                | fibonacci       |    10 |        0.453 | 45.26S / 100000  |
| javascript | graal.js (Singleton)    | fibonacci       |    10 |        0.024 | 2.42S / 100000   |
| javascript | rhino 1.7.14            | fibonacci       |    10 |        0.931 | 93.07S / 100000  |
| javascript | rhino 1.7.14(Singleton) | fibonacci       |    10 |        0.016 | 1.62S / 100000   |
| javascript | nashorn                 | fibonacci       |    40 |     1073.210 | 500.12S / 466    |
| javascript | nashorn (Singleton)     | fibonacci       |    40 |     1275.743 | 500.09S / 392    |
| javascript | graal.js                | fibonacci       |    40 |    27727.611 | 526.82S / 19     |
| javascript | graal.js (Singleton)    | fibonacci       |    40 |    27800.434 | 500.41S / 18     |
| javascript | rhino 1.7.14            | fibonacci       |    40 |    27318.972 | 519.06S / 19     |
| javascript | rhino 1.7.14(Singleton) | fibonacci       |    40 |    27162.609 | 516.09S / 19     |
| javascript | nashorn                 | basicarray      |       |        1.577 | 157.69S / 100000 |
| javascript | nashorn (Singleton)     | basicarray      |       |        0.003 | 0.27S / 100000   |
| javascript | graal.js                | basicarray      |       |        0.447 | 44.67S / 100000  |
| javascript | graal.js (Singleton)    | basicarray      |       |        0.006 | 0.65S / 100000   |
| javascript | rhino 1.7.14            | basicarray      |       |        1.014 | 101.43S / 100000 |
| javascript | rhino 1.7.14(Singleton) | basicarray      |       |        0.003 | 0.30S / 100000   |
| javascript | nashorn                 | basicoperations |       |        1.158 | 115.85S / 100000 |
| javascript | nashorn (Singleton)     | basicoperations |       |        0.001 | 0.09S / 100000   |
| javascript | graal.js                | basicoperations |       |        0.418 | 41.81S / 100000  |
| javascript | graal.js (Singleton)    | basicoperations |       |        0.003 | 0.25S / 100000   |
| javascript | rhino 1.7.14            | basicoperations |       |        0.912 | 91.18S / 100000  |
| javascript | rhino 1.7.14(Singleton) | basicoperations |       |        0.002 | 0.16S / 100000   |
| python     | jython 2.7.3            | fibonacci       |    10 |        0.871 | 87.06S / 100000  |
| python     | jython 2.7.3(Singleton) | fibonacci       |    10 |        0.015 | 1.53S / 100000   |
| python     | jython 2.7.3            | fibonacci       |    40 |    19878.923 | 516.85S / 26     |
| python     | jython 2.7.3(Singleton) | fibonacci       |    40 |    20652.512 | 516.31S / 25     |
| python     | jython 2.7.3            | basicoperations |       |        0.771 | 77.06S / 100000  |
| python     | jython 2.7.3(Singleton) | basicoperations |       |        0.004 | 0.37S / 100000   |
| lua        | luaj                    | fibonacci       |    10 |        0.095 | 9.51S / 100000   |
| lua        | luaj (Singleton)        | fibonacci       |    10 |        0.029 | 2.89S / 100000   |
| lua        | luaj                    | fibonacci       |    40 |    53573.978 | 535.74S / 10     |
| lua        | luaj (Singleton)        | fibonacci       |    40 |    53451.208 | 534.51S / 10     |
| aviator    | aviator                 | fibonacci       |    10 |        2.384 | 238.44S / 100000 |
| aviator    | aviator (Singleton)     | fibonacci       |    10 |        0.102 | 10.19S / 100000  |
| aviator    | aviator                 | fibonacci       |    40 |   288135.044 | 576.27S / 2      |
| aviator    | aviator (Singleton)     | fibonacci       |    40 |   279856.003 | 559.71S / 2      |


### Generate:Oracle Corporation 1.8.0_342

|  LANGUAGE  |       SCRIPT RUNTIME        |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|-----------------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn embedded            | fibonacci       |    10 |        2.304 | 230.41S / 100000 |
| javascript | nashorn embedded(Singleton) | fibonacci       |    10 |        0.002 | 0.16S / 100000   |
| javascript | graal.js                    | fibonacci       |    10 |        0.494 | 49.42S / 100000  |
| javascript | graal.js (Singleton)        | fibonacci       |    10 |        0.042 | 4.22S / 100000   |
| javascript | rhino 1.7.14                | fibonacci       |    10 |        1.060 | 106.04S / 100000 |
| javascript | rhino 1.7.14(Singleton)     | fibonacci       |    10 |        0.019 | 1.86S / 100000   |
| javascript | nashorn embedded            | fibonacci       |    40 |      996.820 | 500.40S / 502    |
| javascript | nashorn embedded(Singleton) | fibonacci       |    40 |     1152.204 | 500.06S / 434    |
| javascript | graal.js                    | fibonacci       |    40 |    35296.246 | 529.44S / 15     |
| javascript | graal.js (Singleton)        | fibonacci       |    40 |    35506.391 | 532.60S / 15     |
| javascript | rhino 1.7.14                | fibonacci       |    40 |    32535.487 | 520.57S / 16     |
| javascript | rhino 1.7.14(Singleton)     | fibonacci       |    40 |    33108.121 | 529.73S / 16     |
| javascript | nashorn embedded            | basicarray      |       |        2.860 | 285.95S / 100000 |
| javascript | nashorn embedded(Singleton) | basicarray      |       |        0.002 | 0.22S / 100000   |
| javascript | graal.js                    | basicarray      |       |        0.462 | 46.19S / 100000  |
| javascript | graal.js (Singleton)        | basicarray      |       |        0.011 | 1.13S / 100000   |
| javascript | rhino 1.7.14                | basicarray      |       |        1.170 | 117.02S / 100000 |
| javascript | rhino 1.7.14(Singleton)     | basicarray      |       |        0.003 | 0.25S / 100000   |
| javascript | nashorn embedded            | basicoperations |       |        2.395 | 239.50S / 100000 |
| javascript | nashorn embedded(Singleton) | basicoperations |       |        0.001 | 0.11S / 100000   |
| javascript | graal.js                    | basicoperations |       |        0.419 | 41.92S / 100000  |
| javascript | graal.js (Singleton)        | basicoperations |       |        0.002 | 0.17S / 100000   |
| javascript | rhino 1.7.14                | basicoperations |       |        1.057 | 105.66S / 100000 |
| javascript | rhino 1.7.14(Singleton)     | basicoperations |       |        0.002 | 0.19S / 100000   |
| python     | jython 2.7.3                | fibonacci       |    10 |        1.089 | 108.87S / 100000 |
| python     | jython 2.7.3(Singleton)     | fibonacci       |    10 |        0.014 | 1.35S / 100000   |
| python     | jython 2.7.3                | fibonacci       |    40 |    20488.774 | 512.22S / 25     |
| python     | jython 2.7.3(Singleton)     | fibonacci       |    40 |    20257.162 | 506.43S / 25     |
| python     | jython 2.7.3                | basicoperations |       |        1.150 | 114.96S / 100000 |
| python     | jython 2.7.3(Singleton)     | basicoperations |       |        0.003 | 0.34S / 100000   |
| lua        | luaj                        | fibonacci       |    10 |        0.093 | 9.34S / 100000   |
| lua        | luaj (Singleton)            | fibonacci       |    10 |        0.034 | 3.36S / 100000   |
| lua        | luaj                        | fibonacci       |    40 |    59765.706 | 537.89S / 9      |
| lua        | luaj (Singleton)            | fibonacci       |    40 |    59806.866 | 538.26S / 9      |
| aviator    | aviator                     | fibonacci       |    10 |        1.504 | 150.43S / 100000 |
| aviator    | aviator (Singleton)         | fibonacci       |    10 |        0.092 | 9.22S / 100000   |
| aviator    | aviator                     | fibonacci       |    40 |   246648.824 | 739.95S / 3      |
| aviator    | aviator (Singleton)         | fibonacci       |    40 |   245835.397 | 737.51S / 3      |


