# Vendor artefacts

`javapos-1.15.8.jar`

The JavaPOS reference implementation, published as `org.javapos:javapos:1.15.8`
by the JavaPOS Working Group. Licensed under the Common Public License 1.0:
<https://github.com/JavaPOSWorkingGroup/javapos>

`slf4j-api-1.7.36.jar`, `slf4j-nop-1.7.36.jar`

Runtime dependencies of the JavaPOS library. The NOP binding keeps the library
quiet unless a logging backend is added explicitly.

`northwind-javapos-driver-1.2.1.tgz`

The Northwind NW-CD200 cash drawer JavaPOS service, version 1.2.1. The vendor
distributes the service as a tarball; `make deps` unpacks it into `lib/`, next
to the JavaPOS API jar, so that both end up on the runtime class path.
