### Generate:2023-03-13 17:03:37

### Generate:Oracle Corporation 17.0.2

|  LANGUAGE  |   SCRIPT RUNTIME    |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER     |
|------------|---------------------|-----------------|-------|--------------|-----------------|
| javascript | nashorn             | fibonacci       |    10 |        2.268 | 50.00S / 22048  |
| javascript | nashorn (Compiled)  | fibonacci       |    10 |        0.003 | 0.29S / 100000  |
| javascript | graal.js            | fibonacci       |    10 |        0.592 | 50.00S / 84451  |
| javascript | graal.js (Compiled) | fibonacci       |    10 |        0.019 | 1.90S / 100000  |
| javascript | rhino               | fibonacci       |    10 |        0.946 | 50.00S / 52830  |
| javascript | rhino (Compiled)    | fibonacci       |    10 |        0.020 | 1.98S / 100000  |
| javascript | nashorn             | fibonacci       |    40 |     1079.297 | 50.73S / 47     |
| javascript | nashorn (Compiled)  | fibonacci       |    40 |     1202.388 | 50.50S / 42     |
| javascript | graal.js            | fibonacci       |    40 |    28495.374 | 56.99S / 2      |
| javascript | graal.js (Compiled) | fibonacci       |    40 |    28302.582 | 56.61S / 2      |
| javascript | rhino               | fibonacci       |    40 |    35878.319 | 71.76S / 2      |
| javascript | rhino (Compiled)    | fibonacci       |    40 |    35959.519 | 71.92S / 2      |
| javascript | nashorn             | basicarray      |       |        1.926 | 50.00S / 25961  |
| javascript | nashorn (Compiled)  | basicarray      |       |        0.002 | 0.21S / 100000  |
| javascript | graal.js            | basicarray      |       |        0.644 | 50.04S / 77728  |
| javascript | graal.js (Compiled) | basicarray      |       |        0.008 | 0.76S / 100000  |
| javascript | rhino               | basicarray      |       |        1.008 | 50.00S / 49593  |
| javascript | rhino (Compiled)    | basicarray      |       |        0.003 | 0.32S / 100000  |
| javascript | nashorn             | basicoperations |       |        1.227 | 50.00S / 40765  |
| javascript | nashorn (Compiled)  | basicoperations |       |        0.001 | 0.08S / 100000  |
| javascript | graal.js            | basicoperations |       |        0.600 | 50.00S / 83346  |
| javascript | graal.js (Compiled) | basicoperations |       |        0.002 | 0.16S / 100000  |
| javascript | rhino               | basicoperations |       |        0.865 | 50.00S / 57782  |
| javascript | rhino (Compiled)    | basicoperations |       |        0.002 | 0.15S / 100000  |
| python     | jython              | fibonacci       |    10 |        1.040 | 50.00S / 48086  |
| python     | jython (Compiled)   | fibonacci       |    10 |        0.015 | 1.49S / 100000  |
| python     | jython              | fibonacci       |    40 |    21286.836 | 63.86S / 3      |
| python     | jython (Compiled)   | fibonacci       |    40 |    21623.578 | 64.87S / 3      |
| python     | jython              | basicoperations |       |        0.763 | 50.00S / 65551  |
| python     | jython (Compiled)   | basicoperations |       |        0.004 | 0.39S / 100000  |
| lua        | luaj                | fibonacci       |    10 |        0.093 | 9.32S / 100000  |
| lua        | luaj (Compiled)     | fibonacci       |    10 |        0.027 | 2.69S / 100000  |
| lua        | luaj                | fibonacci       |    40 |    50590.179 | 50.59S / 1      |
| lua        | luaj (Compiled)     | fibonacci       |    40 |    49898.538 | 99.80S / 2      |
| aviator    | aviator             | fibonacci       |    10 |        1.742 | 50.01S / 28715  |
| aviator    | aviator (Compiled)  | fibonacci       |    10 |        0.106 | 10.60S / 100000 |
| aviator    | aviator             | fibonacci       |    40 |   297102.682 | 297.10S / 1     |
| aviator    | aviator (Compiled)  | fibonacci       |    40 |   289377.082 | 289.38S / 1     |
| groovy     | groovy              | fibonacci       |    10 |        3.598 | 50.00S / 13895  |
| groovy     | groovy (Compiled)   | fibonacci       |    10 |        0.100 | 9.97S / 100000  |
| groovy     | groovy              | fibonacci       |    40 |    20429.794 | 61.29S / 3      |
| groovy     | groovy (Compiled)   | fibonacci       |    40 |    20422.331 | 61.27S / 3      |
| ruby       | jruby               | fibonacci       |    10 |        0.651 | 50.00S / 76815  |
| ruby       | jruby (Compiled)    | fibonacci       |    10 |        0.376 | 37.57S / 100000 |
| ruby       | jruby               | fibonacci       |    40 |        0.446 | 44.56S / 100000 |
| ruby       | jruby (Compiled)    | fibonacci       |    40 |        0.388 | 38.75S / 100000 |
| kotlin     | kotlin              | fibonacci       |    10 |      519.428 | 50.38S / 97     |
| kotlin     | kotlin (Compiled)   | fibonacci       |    10 |        0.027 | 2.68S / 100000  |
| kotlin     | kotlin              | fibonacci       |    40 |      885.721 | 50.49S / 57     |
| kotlin     | kotlin (Compiled)   | fibonacci       |    40 |      530.541 | 50.40S / 95     |
| scala      | scala               | fibonacci       |    10 |      123.688 | 50.09S / 405    |
| scala      | scala               | fibonacci       |    40 |      830.231 | 50.64S / 61     |
| beanshell  | beanshell 2.0b6     | fibonacci       |    10 |        1.033 | 50.00S / 48407  |


### Generate:Oracle Corporation 1.8.0_342

|  LANGUAGE  |  SCRIPT RUNTIME  |     SCRIPT      | PARAM | AVG MILL SEC |     COUNTER     |
|------------|------------------|-----------------|-------|--------------|-----------------|
| javascript | nashorn embedded | fibonacci       |    10 |        2.138 | 50.00S / 23389  |
| javascript | nashorn embedded | fibonacci       |    10 |        0.002 | 0.21S / 100000  |
| javascript | graal.js         | fibonacci       |    10 |        0.555 | 50.00S / 90079  |
| javascript | graal.js         | fibonacci       |    10 |        0.021 | 2.14S / 100000  |
| javascript | rhino            | fibonacci       |    10 |        1.118 | 50.00S / 44713  |
| javascript | rhino            | fibonacci       |    10 |        0.025 | 2.46S / 100000  |
| javascript | nashorn embedded | fibonacci       |    40 |      927.877 | 50.11S / 54     |
| javascript | nashorn embedded | fibonacci       |    40 |     1082.924 | 50.90S / 47     |
| javascript | graal.js         | fibonacci       |    40 |    32851.876 | 65.70S / 2      |
| javascript | graal.js         | fibonacci       |    40 |    32962.896 | 65.93S / 2      |
| javascript | rhino            | fibonacci       |    40 |    44498.900 | 89.00S / 2      |
| javascript | rhino            | fibonacci       |    40 |    44522.539 | 89.05S / 2      |
| javascript | nashorn embedded | basicarray      |       |        2.405 | 50.00S / 20788  |
| javascript | nashorn embedded | basicarray      |       |        0.002 | 0.22S / 100000  |
| javascript | graal.js         | basicarray      |       |        0.515 | 50.01S / 97188  |
| javascript | graal.js         | basicarray      |       |        0.006 | 0.62S / 100000  |
| javascript | rhino            | basicarray      |       |        1.201 | 50.00S / 41624  |
| javascript | rhino            | basicarray      |       |        0.002 | 0.22S / 100000  |
| javascript | nashorn embedded | basicoperations |       |        1.956 | 50.10S / 25611  |
| javascript | nashorn embedded | basicoperations |       |        0.001 | 0.06S / 100000  |
| javascript | graal.js         | basicoperations |       |        0.489 | 48.90S / 100000 |
| javascript | graal.js         | basicoperations |       |        0.002 | 0.15S / 100000  |
| javascript | rhino            | basicoperations |       |        1.005 | 50.00S / 49735  |
| javascript | rhino            | basicoperations |       |        0.002 | 0.15S / 100000  |
| python     | jython           | fibonacci       |    10 |        1.315 | 50.00S / 38035  |
| python     | jython           | fibonacci       |    10 |        0.013 | 1.32S / 100000  |
| python     | jython           | fibonacci       |    40 |    18678.613 | 56.04S / 3      |
| python     | jython           | fibonacci       |    40 |    18887.018 | 56.66S / 3      |
| python     | jython           | basicoperations |       |        1.188 | 50.00S / 42085  |
| python     | jython           | basicoperations |       |        0.004 | 0.44S / 100000  |
| lua        | luaj             | fibonacci       |    10 |        0.099 | 9.94S / 100000  |
| lua        | luaj             | fibonacci       |    10 |        0.033 | 3.29S / 100000  |
| lua        | luaj             | fibonacci       |    40 |    57259.838 | 57.26S / 1      |
| lua        | luaj             | fibonacci       |    40 |    56945.458 | 56.95S / 1      |
| aviator    | aviator          | fibonacci       |    10 |        1.533 | 50.00S / 32613  |
| aviator    | aviator          | fibonacci       |    10 |        0.572 | 51.08S / 89260  |
| aviator    | aviator          | fibonacci       |    40 |   395796.873 | 395.80S / 1     |
| aviator    | aviator          | fibonacci       |    40 |   227724.698 | 227.72S / 1     |
| groovy     | groovy           | fibonacci       |    10 |        7.946 | 50.70S / 6381   |
| groovy     | groovy           | fibonacci       |    10 |        1.942 | 50.37S / 25935  |
| groovy     | groovy           | fibonacci       |    40 |   222373.273 | 222.37S / 1     |
| groovy     | groovy           | fibonacci       |    40 |    16950.172 | 50.85S / 3      |
| ruby       | jruby            | fibonacci       |    10 |        0.469 | 46.87S / 100000 |
| ruby       | jruby            | fibonacci       |    10 |        0.285 | 28.52S / 100000 |
| ruby       | jruby            | fibonacci       |    40 |        0.305 | 30.53S / 100000 |
| ruby       | jruby            | fibonacci       |    40 |        0.251 | 25.08S / 100000 |
| kotlin     | kotlin           | fibonacci       |    10 |      517.453 | 50.19S / 97     |
| kotlin     | kotlin           | fibonacci       |    10 |        0.052 | 5.22S / 100000  |
| kotlin     | kotlin           | fibonacci       |    40 |      830.833 | 50.68S / 61     |
| kotlin     | kotlin           | fibonacci       |    40 |      526.237 | 50.52S / 96     |
| scala      | scala            | fibonacci       |    10 |       75.801 | 50.03S / 660    |
| scala      | scala            | fibonacci       |    40 |      793.999 | 50.02S / 63     |
| beanshell  | beanshell 2.0b6  | fibonacci       |    10 |        1.343 | 50.00S / 37240  |


