### Generate:2023-03-10 16:57:35

### Generate:Oracle Corporation 1.8.0_342

|  LANGUAGE  |     SCRIPT RUNTIME      |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER      |
|------------|-------------------------|-----------------|-------|--------------|------------------|
| javascript | nashorn                 | fibonacci       |    10 |        2.812 | 281.17S / 100000 |
| javascript | nashorn (Singleton)     | fibonacci       |    10 |        0.003 | 0.30S / 100000   |
| javascript | graal.js                | fibonacci       |    10 |        0.793 | 79.27S / 100000  |
| javascript | graal.js (Singleton)    | fibonacci       |    10 |        0.032 | 3.24S / 100000   |
| javascript | rhino                   | fibonacci       |    10 |        1.371 | 137.11S / 100000 |
| javascript | rhino (Singleton)       | fibonacci       |    10 |        0.036 | 3.65S / 100000   |
| javascript | nashorn                 | fibonacci       |    40 |     1151.601 | 500.95S / 435    |
| javascript | nashorn (Singleton)     | fibonacci       |    40 |     1318.626 | 501.08S / 380    |
| javascript | graal.js                | fibonacci       |    40 |    35775.064 | 500.85S / 14     |
| javascript | graal.js (Singleton)    | fibonacci       |    40 |    35507.499 | 532.61S / 15     |
| javascript | rhino                   | fibonacci       |    40 |    51769.789 | 517.70S / 10     |
| javascript | rhino (Singleton)       | fibonacci       |    40 |    52158.461 | 521.58S / 10     |
| javascript | nashorn                 | basicarray      |       |        3.170 | 317.02S / 100000 |
| javascript | nashorn (Singleton)     | basicarray      |       |        0.003 | 0.32S / 100000   |
| javascript | graal.js                | basicarray      |       |        0.688 | 68.78S / 100000  |
| javascript | graal.js (Singleton)    | basicarray      |       |        0.009 | 0.87S / 100000   |
| javascript | rhino                   | basicarray      |       |        1.442 | 144.17S / 100000 |
| javascript | rhino (Singleton)       | basicarray      |       |        0.003 | 0.31S / 100000   |
| javascript | nashorn                 | basicoperations |       |        2.516 | 251.59S / 100000 |
| javascript | nashorn (Singleton)     | basicoperations |       |        0.001 | 0.11S / 100000   |
| javascript | graal.js                | basicoperations |       |        0.649 | 64.86S / 100000  |
| javascript | graal.js (Singleton)    | basicoperations |       |        0.002 | 0.21S / 100000   |
| javascript | rhino                   | basicoperations |       |        1.201 | 120.11S / 100000 |
| javascript | rhino (Singleton)       | basicoperations |       |        0.004 | 0.40S / 100000   |
| python     | jython 2.7.3            | fibonacci       |    10 |        1.421 | 142.08S / 100000 |
| python     | jython 2.7.3(Singleton) | fibonacci       |    10 |        0.016 | 1.63S / 100000   |
| python     | jython 2.7.3            | fibonacci       |    40 |    24452.002 | 513.49S / 21     |
| python     | jython 2.7.3(Singleton) | fibonacci       |    40 |    24587.167 | 516.33S / 21     |
| python     | jython 2.7.3            | basicoperations |       |        1.567 | 156.69S / 100000 |
| python     | jython 2.7.3(Singleton) | basicoperations |       |        0.005 | 0.50S / 100000   |
| lua        | luaj                    | fibonacci       |    10 |        0.143 | 14.28S / 100000  |
| lua        | luaj (Singleton)        | fibonacci       |    10 |        0.037 | 3.66S / 100000   |
| lua        | luaj                    | fibonacci       |    40 |    75182.653 | 526.28S / 7      |
| lua        | luaj (Singleton)        | fibonacci       |    40 |    74272.839 | 519.91S / 7      |


