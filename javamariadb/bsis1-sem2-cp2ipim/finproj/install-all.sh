#!/bin/bash
ls -1 install* | while read line; do ./$line; done
