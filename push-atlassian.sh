#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
args=(-B -ntp -f jaxb-ri/pom.xml -Ddev -pl :jaxb-impl -am -DdeployAtEnd=true)
case "${1:---local}" in
    --local)
        repo="$(pwd)/jaxb-ri/target/atlassian-repository"
        args+=("-DaltDeploymentRepository=local-stage::file://$repo")
        ;;
    --deploy)
        version=$(sed -n 's/^    <version>\(.*\)<\/version>$/\1/p' jaxb-ri/boms/bom/pom.xml)
        if [[ ! $version =~ ^2\.3\.9-atlassian-[1-9][0-9]*(-SNAPSHOT)?$ ]]; then
            echo "Unexpected fork version: $version" >&2
            exit 1
        fi
        ;;
    *) echo "Usage: $0 [--local|--deploy]" >&2; exit 2 ;;
esac
exec mvn "${args[@]}" clean deploy
