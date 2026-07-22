## Summary

<!-- What changed and why? -->

## Type of change

- [ ] Feature
- [ ] Bug fix
- [ ] Documentation
- [ ] Refactor / chore
- [ ] CI / tooling

## Test plan

- [ ] `cd backend && mvn -B clean package`
- [ ] Manual check: `Admin?func=getVersion` / `Extractor?func=extract&resource_type=contact&resource_id=10002`

## Security

- [ ] No secrets or customer data committed
- [ ] Tokens not logged or returned by `currentConfig`
