# amoeba-disk
Amoeba disks are virtual block devices stored in [Aspen](https://github.com/aspen-ddp/aspen), a distributed data platform. The `amoeba-disk` program
manages them and serves them to the Linux kernel's TCMU target, which can export them as iSCSI LUNs. A disk can be served
by one host, or by two with multipath failover.

- [The setup guide](docs/amoeba-disk-tcmu-setup.md) goes from nothing to a mounted disk, and covers failover, growing and
  troubleshooting
- [The end-to-end scripts](scripts/amoeba-disk-e2e/README.md) set up and test a disk on a real kernel, as root
- [The design document](src/main/scala/io/github/aspen_ddp/amoebadisk/DESIGN.md) explains how it works

## Building
amoeba-disk uses [Aspen](https://github.com/aspen-ddp/aspen) as a library. Aspen is not published to a public repository yet, so build it first. This
needs a JDK, version 22 or newer, and sbt (the Scala Build Tool):

```
git clone https://github.com/aspen-ddp/aspen.git
cd aspen
git submodule update --init
sbt publishLocal
```

Then, in a checkout of this repository beside it:

```
sbt compile
```

Run `sbt publishLocal` in Aspen again after any change to it that should be seen here. `sbt test` runs the tests, which
need no running Aspen system.

## Managing disks
Disks are managed with the `amoeba-disk` program (all commands also
take the usual `--bootstrap-host` option):

```
amoeba-disk create <client-config> <disk-name> <size> --group <group-name> [--block-size 512|4096]
    [--write-cache write-through|write-back] [--access single|alua]
amoeba-disk list <client-config>
amoeba-disk grow <client-config> <disk-name> <new-size>
amoeba-disk delete <client-config> <disk-name>
amoeba-disk set-write-cache <client-config> <disk-name> write-through|write-back
amoeba-disk set-access <client-config> <disk-name> single|alua
```

Sizes are byte counts with an optional `K`, `M`, `G` or `T` binary suffix (`100G`). The size must be a multiple of
the logical block size (4096 by default). The disk's objects, its block map included, are allocated from the given
allocation group, which must have a maximum slice size; a disk can then grow beyond any one pool by adding pools to
the group. Disks can only grow. `amoeba-disk delete` removes the disk and
all of its data.

Two settings control how a disk behaves:

* **Write cache**: with `write-through`, the default, a write completes once it has been committed to Aspen. With `write-back`,
  it completes as soon as it is in the memory of the server and becomes durable when the disk is flushed. This is faster, but
  if `amoeba-disk serve` restarts while a filesystem on the disk is mounted, the filesystem can be silently corrupted.
* **Access**: a `single` disk, the default, is served by one host at a time. An `alua` disk may be added on several hosts,
  which lets the initiator fail over from one to another with multipath. It cannot be combined with `write-back`.

A changed setting takes effect once the disk's servers have been restarted. Read [the setup guide](docs/amoeba-disk-tcmu-setup.md) before
changing either of them on a disk that is in use.

## Serving disks
`amoeba-disk serve` is a daemon that serves disks to the Linux kernel's TCMU target (LIO's `user:aspen` backstore), so
they can be exported as iSCSI LUNs. It replaces tcmu-runner, which must be stopped, and must run as root:

```
sudo amoeba-disk serve <client-config> [--network-cache-dir <dir>] [--bootstrap-host ...]
```

It owns the `org.kernel.TCMUService1` D-Bus name (install `deploy/dbus/org.kernel.TCMUService1.conf` in
`/etc/dbus-1/system.d/`), so targetcli can create backstores with
`targetcli /backstores/user:aspen create name=<name> size=<size> cfgstring=<disk>`. `--network-cache-dir` persists
network lookups across restarts and must not be shared with another process. See [the setup guide](docs/amoeba-disk-tcmu-setup.md) for
the full setup.
